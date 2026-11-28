package com.example.demo.dto;

import java.time.Instant;

import com.example.demo.entity.SessionStatus;

public record SubmitTurnResponse(
		Long sessionId,
		TurnResponse turn,
		SessionStatus status,
		Integer heartPower,
		Integer trustLevel,
		Instant completedAt) {
}
