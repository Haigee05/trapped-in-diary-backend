package com.example.demo.dto;

import java.time.Instant;

import com.example.demo.entity.UserRole;

public record RegisterResponse(
		Long id,
		String username,
		String email,
		UserRole role,
		Instant createdAt) {
}
