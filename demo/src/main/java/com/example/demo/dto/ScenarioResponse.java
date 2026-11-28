package com.example.demo.dto;

public record ScenarioResponse(
		Long id,
		String title,
		Integer chapterNumber,
		String location,
		String description) {
}
