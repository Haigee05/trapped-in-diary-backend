package com.example.demo.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.example.demo.dto.ScenarioResponse;
import com.example.demo.dto.StartSessionRequest;
import com.example.demo.dto.StartSessionResponse;
import com.example.demo.entity.GameSession;
import com.example.demo.entity.Scenario;
import com.example.demo.entity.SessionStatus;
import com.example.demo.entity.User;
import com.example.demo.exception.ApiException;
import com.example.demo.repository.GameSessionRepository;
import com.example.demo.repository.ScenarioRepository;
import com.example.demo.repository.UserRepository;

@Service
public class GameSessionService {

	private static final int INITIAL_HEART_POWER = 100;
	private static final int INITIAL_TRUST_LEVEL = 50;

	private final GameSessionRepository gameSessionRepository;
	private final ScenarioRepository scenarioRepository;
	private final UserRepository userRepository;

	public GameSessionService(GameSessionRepository gameSessionRepository,
			ScenarioRepository scenarioRepository,
			UserRepository userRepository) {
		this.gameSessionRepository = gameSessionRepository;
		this.scenarioRepository = scenarioRepository;
		this.userRepository = userRepository;
	}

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

}
