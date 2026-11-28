package com.example.demo.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.StartSessionRequest;
import com.example.demo.dto.StartSessionResponse;
import com.example.demo.service.GameSessionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/game-sessions")
public class GameSessionController {

	private final GameSessionService gameSessionService;

	public GameSessionController(GameSessionService gameSessionService) {
		this.gameSessionService = gameSessionService;
	}

	@PostMapping("/start")
	public StartSessionResponse startSession(
			@AuthenticationPrincipal Jwt jwt,
			@Valid @RequestBody StartSessionRequest request) {
		return gameSessionService.startSession(jwt.getSubject(), request);
	}

}
