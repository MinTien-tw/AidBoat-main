package com.example.AidLink.dto.Turnstile;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TurnstileResponse(
		boolean success,
		@JsonProperty("error-codes") List<String> errorCodes) {

		}
