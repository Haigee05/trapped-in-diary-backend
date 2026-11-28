package com.example.demo.dto;

import java.time.Instant;

import com.example.demo.entity.SessionStatus;

public record StartSessionResponse(
		Long sessionId,
		ScenarioResponse scenario,
		SessionStatus status,
		Integer heartPower,
		Integer trustLevel,
		Instant startedAt) {
}
