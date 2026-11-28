package com.example.demo.dto;

import jakarta.validation.constraints.NotNull;

public record ConsentRequest(
		@NotNull Boolean consentGiven) {
}
