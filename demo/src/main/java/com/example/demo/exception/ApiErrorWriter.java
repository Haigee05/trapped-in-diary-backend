package com.example.demo.exception;

import java.io.IOException;
import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;


import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class ApiErrorWriter {

	public void write(HttpServletRequest request, HttpServletResponse response, HttpStatus status, String message)
			throws IOException {
		response.setStatus(status.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setCharacterEncoding("UTF-8");
		response.getWriter().write("{\"timestamp\":\"" + Instant.now()
				+ "\",\"status\":" + status.value()
				+ ",\"error\":\"" + escapeJson(status.getReasonPhrase())
				+ "\",\"message\":\"" + escapeJson(message)
				+ "\",\"path\":\"" + escapeJson(request.getRequestURI())
				+ "\",\"details\":null}");
	}

	private String escapeJson(String value) {
		return value == null ? "" : value.replace("\\", "\\\\")
				.replace("\"", "\\\"")
				.replace("\r", "\\r")
				.replace("\n", "\\n")
				.replace("\t", "\\t");
	}

}
