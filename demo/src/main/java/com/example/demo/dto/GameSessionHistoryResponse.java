package com.example.demo.dto;

import java.time.Instant;

import com.example.demo.entity.SessionStatus;

public record GameSessionHistoryResponse(
		Long sessionId,
		ScenarioResponse scenario,
		SessionStatus status,
		Integer heartPower,
		Integer trustLevel,
		Instant startedAt,
		Instant completedAt) {
}
