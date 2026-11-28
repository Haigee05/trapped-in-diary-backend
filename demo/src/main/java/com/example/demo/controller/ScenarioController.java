package com.example.demo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.ScenarioResponse;
import com.example.demo.entity.Scenario;
import com.example.demo.exception.ApiException;
import com.example.demo.repository.ScenarioRepository;

@RestController
@RequestMapping("/api/scenarios")
public class ScenarioController {

	private final ScenarioRepository scenarioRepository;

	public ScenarioController(ScenarioRepository scenarioRepository) {
		this.scenarioRepository = scenarioRepository;
	}

	@GetMapping
	public List<ScenarioResponse> getScenarios() {
		return scenarioRepository.findAllByOrderByChapterNumberAsc().stream()
				.map(ScenarioController::toResponse)
				.toList();
	}

	@GetMapping("/{id}")
	public ScenarioResponse getScenario(@PathVariable Long id) {
		Scenario scenario = scenarioRepository.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ไม่พบสถานการณ์ที่ระบุ"));
		return toResponse(scenario);
	}

	private static ScenarioResponse toResponse(Scenario scenario) {
		return new ScenarioResponse(
				scenario.getId(),
				scenario.getTitle(),
				scenario.getChapterNumber(),
				scenario.getLocation(),
				scenario.getDescription());
	}

}
