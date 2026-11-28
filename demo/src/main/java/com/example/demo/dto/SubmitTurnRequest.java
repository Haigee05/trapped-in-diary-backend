package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SubmitTurnRequest(
		@NotBlank @Size(max = 5000) String message,
		@NotNull Integer trustDelta) {
}
