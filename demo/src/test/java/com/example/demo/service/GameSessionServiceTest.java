package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.demo.dto.SubmitTurnRequest;
import com.example.demo.entity.ConversationTurn;
import com.example.demo.entity.GameSession;
import com.example.demo.entity.MessageSender;
import com.example.demo.entity.SessionStatus;
import com.example.demo.exception.ApiException;
import com.example.demo.repository.ConversationTurnRepository;
import com.example.demo.repository.GameSessionRepository;
import com.example.demo.repository.ScenarioRepository;
import com.example.demo.repository.UserRepository;

class GameSessionServiceTest {

	private GameSessionRepository gameSessionRepository;
	private ConversationTurnRepository conversationTurnRepository;
	private GameSessionService gameSessionService;

	@BeforeEach
	void setUp() {
		gameSessionRepository = mock(GameSessionRepository.class);
		conversationTurnRepository = mock(ConversationTurnRepository.class);
		gameSessionService = new GameSessionService(
				gameSessionRepository,
				conversationTurnRepository,
				mock(ScenarioRepository.class),
				mock(UserRepository.class));
		when(gameSessionRepository.save(any(GameSession.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));
	}

	@Test
	void submitTurnClampsTrustAndCompletesAtTrustThreshold() {
		GameSession session = activeSession(3, 79);
		when(gameSessionRepository.findOwnedByIdForUpdate(12L, "student"))
				.thenReturn(Optional.of(session));
		when(conversationTurnRepository.save(any(ConversationTurn.class))).thenAnswer(invocation -> {
			ConversationTurn turn = invocation.getArgument(0);
			turn.setId(34L);
			return turn;
		});

		var response = gameSessionService.submitTurn("student", 12L, new SubmitTurnRequest("Hello", 50));

		assertEquals(2, response.heartPower());
		assertEquals(100, response.trustLevel());
		assertEquals(SessionStatus.COMPLETED, response.status());
		assertNotNull(response.completedAt());
		assertEquals(MessageSender.PLAYER, response.turn().sender());
		assertEquals(50, response.turn().trustDelta());
		verify(gameSessionRepository).save(session);
	}

	@Test
	void submitTurnClampsTrustAtZeroAndCompletesWhenHeartRunsOut() {
		GameSession session = activeSession(1, 30);
		when(gameSessionRepository.findOwnedByIdForUpdate(12L, "student"))
				.thenReturn(Optional.of(session));
		when(conversationTurnRepository.save(any(ConversationTurn.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		var response = gameSessionService.submitTurn("student", 12L, new SubmitTurnRequest("Hello", -100));

		assertEquals(0, response.heartPower());
		assertEquals(0, response.trustLevel());
		assertEquals(SessionStatus.COMPLETED, response.status());
		assertNotNull(response.completedAt());
	}

	@Test
	void submitTurnKeepsSessionInProgressWhenNoEndConditionIsMet() {
		GameSession session = activeSession(4, 40);
		when(gameSessionRepository.findOwnedByIdForUpdate(12L, "student"))
				.thenReturn(Optional.of(session));
		when(conversationTurnRepository.save(any(ConversationTurn.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		var response = gameSessionService.submitTurn("student", 12L, new SubmitTurnRequest("Hello", 2));

		assertEquals(3, response.heartPower());
		assertEquals(42, response.trustLevel());
		assertEquals(SessionStatus.IN_PROGRESS, response.status());
		assertNull(response.completedAt());
	}

	@Test
	void submitTurnRejectsCompletedSession() {
		GameSession session = activeSession(1, 30);
		session.setStatus(SessionStatus.COMPLETED);
		when(gameSessionRepository.findOwnedByIdForUpdate(12L, "student"))
				.thenReturn(Optional.of(session));

		assertThrows(ApiException.class,
				() -> gameSessionService.submitTurn("student", 12L, new SubmitTurnRequest("Hello", 1)));
	}

	private static GameSession activeSession(int heartPower, int trustLevel) {
		GameSession session = new GameSession();
		session.setId(12L);
		session.setHeartPower(heartPower);
		session.setTrustLevel(trustLevel);
		session.setStatus(SessionStatus.IN_PROGRESS);
		return session;
	}

}
