package com.example.demo.dto;

import java.time.Instant;

import com.example.demo.entity.MessageSender;

public record TurnResponse(
		Long id,
		MessageSender sender,
		String message,
		Integer trustDelta,
		Instant createdAt) {
}
