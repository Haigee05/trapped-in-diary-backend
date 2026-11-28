package com.example.demo.dto;

import java.time.Instant;

import com.example.demo.entity.UserRole;

public record UserProfileResponse(
		Long id,
		String username,
		String email,
		UserRole role,
		Instant createdAt,
		boolean consentGiven) {
}
