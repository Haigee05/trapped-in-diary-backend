package com.example.demo.dto;

import com.example.demo.entity.UserRole;

public record LoginResponse(
		String token,
		String tokenType,
		long expiresIn,
		String username,
		UserRole role) {
}
