package com.example.demo.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.GameSessionHistoryResponse;
import com.example.demo.dto.SubmitTurnRequest;
import com.example.demo.dto.SubmitTurnResponse;
import com.example.demo.dto.StartSessionRequest;
import com.example.demo.dto.StartSessionResponse;
import com.example.demo.service.GameSessionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping({ "/api/sessions", "/api/game-sessions" })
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

	@PostMapping("/{id}/submit")
	public SubmitTurnResponse submitTurn(
			@AuthenticationPrincipal Jwt jwt,
			@PathVariable Long id,
			@Valid @RequestBody SubmitTurnRequest request) {
		return gameSessionService.submitTurn(jwt.getSubject(), id, request);
	}

	@GetMapping("/my")
	public List<GameSessionHistoryResponse> getMySessions(@AuthenticationPrincipal Jwt jwt) {
		return gameSessionService.getMySessions(jwt.getSubject());
	}

}
