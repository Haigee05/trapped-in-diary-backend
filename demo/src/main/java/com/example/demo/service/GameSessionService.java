package com.example.demo.service;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.GameSessionHistoryResponse;
import com.example.demo.dto.ScenarioResponse;
import com.example.demo.dto.SubmitTurnRequest;
import com.example.demo.dto.SubmitTurnResponse;
import com.example.demo.dto.StartSessionRequest;
import com.example.demo.dto.StartSessionResponse;
import com.example.demo.dto.TurnResponse;
import com.example.demo.entity.ConversationTurn;
import com.example.demo.entity.GameSession;
import com.example.demo.entity.MessageSender;
import com.example.demo.entity.Scenario;
import com.example.demo.entity.SessionStatus;
import com.example.demo.entity.User;
import com.example.demo.exception.ApiException;
import com.example.demo.repository.ConversationTurnRepository;
import com.example.demo.repository.GameSessionRepository;
import com.example.demo.repository.ScenarioRepository;
import com.example.demo.repository.UserRepository;

@Service
public class GameSessionService {

	private static final int INITIAL_HEART_POWER = 100;
	private static final int INITIAL_TRUST_LEVEL = 50;

	private final GameSessionRepository gameSessionRepository;
	private final ConversationTurnRepository conversationTurnRepository;
	private final ScenarioRepository scenarioRepository;
	private final UserRepository userRepository;

	public GameSessionService(GameSessionRepository gameSessionRepository,
			ConversationTurnRepository conversationTurnRepository,
			ScenarioRepository scenarioRepository,
			UserRepository userRepository) {
		this.gameSessionRepository = gameSessionRepository;
		this.conversationTurnRepository = conversationTurnRepository;
		this.scenarioRepository = scenarioRepository;
		this.userRepository = userRepository;
	}

	@Transactional
	public StartSessionResponse startSession(String username, StartSessionRequest request) {
		User user = userRepository.findByUsername(username)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ไม่พบผู้ใช้"));
		Scenario scenario = scenarioRepository.findById(request.scenarioId())
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ไม่พบสถานการณ์ที่ระบุ"));

		GameSession session = new GameSession();
		session.setUser(user);
		session.setScenario(scenario);
		session.setStatus(SessionStatus.IN_PROGRESS);
		session.setHeartPower(INITIAL_HEART_POWER);
		session.setTrustLevel(INITIAL_TRUST_LEVEL);

		GameSession saved = gameSessionRepository.save(session);
		return new StartSessionResponse(
				saved.getId(),
				new ScenarioResponse(
						scenario.getId(),
						scenario.getTitle(),
						scenario.getChapterNumber(),
						scenario.getLocation(),
						scenario.getDescription()),
				saved.getStatus(),
				saved.getHeartPower(),
				saved.getTrustLevel(),
				saved.getStartedAt());
	}

	@Transactional
	public SubmitTurnResponse submitTurn(String username, Long sessionId, SubmitTurnRequest request) {
		GameSession session = gameSessionRepository.findOwnedByIdForUpdate(sessionId, username)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ไม่พบเกมที่ระบุ"));
		if (session.getStatus() == SessionStatus.COMPLETED) {
			throw new ApiException(HttpStatus.CONFLICT, "เกมนี้จบแล้ว");
		}

		ConversationTurn turn = new ConversationTurn();
		turn.setSession(session);
		turn.setSender(MessageSender.PLAYER);
		turn.setMessage(request.message());
		turn.setTrustDelta(request.trustDelta());
		ConversationTurn savedTurn = conversationTurnRepository.save(turn);

		int heartPower = Math.max(0, session.getHeartPower() - 1);
		int trustLevel = (int) Math.max(0L,
				Math.min(100L, (long) session.getTrustLevel() + request.trustDelta()));
		session.setHeartPower(heartPower);
		session.setTrustLevel(trustLevel);

		boolean completed = heartPower <= 0 || trustLevel >= 80;
		session.setStatus(completed ? SessionStatus.COMPLETED : SessionStatus.IN_PROGRESS);
		session.setCompletedAt(completed ? Instant.now() : null);
		GameSession savedSession = gameSessionRepository.save(session);

		return new SubmitTurnResponse(
				savedSession.getId(),
				new TurnResponse(
						savedTurn.getId(),
						savedTurn.getSender(),
						savedTurn.getMessage(),
						savedTurn.getTrustDelta(),
						savedTurn.getCreatedAt()),
				savedSession.getStatus(),
				savedSession.getHeartPower(),
				savedSession.getTrustLevel(),
				savedSession.getCompletedAt());
	}

	@Transactional(readOnly = true)
	public List<GameSessionHistoryResponse> getMySessions(String username) {
		return gameSessionRepository.findByUser_UsernameOrderByStartedAtDesc(username).stream()
				.map(session -> new GameSessionHistoryResponse(
						session.getId(),
						toScenarioResponse(session.getScenario()),
						session.getStatus(),
						session.getHeartPower(),
						session.getTrustLevel(),
						session.getStartedAt(),
						session.getCompletedAt()))
				.toList();
	}

	private static ScenarioResponse toScenarioResponse(Scenario scenario) {
		return new ScenarioResponse(
				scenario.getId(),
				scenario.getTitle(),
				scenario.getChapterNumber(),
				scenario.getLocation(),
				scenario.getDescription());
	}

}
