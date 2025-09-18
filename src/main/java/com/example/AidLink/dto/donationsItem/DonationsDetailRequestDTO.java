package com.example.AidLink.dto.donationsItem;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public record DonationsDetailRequestDTO(
		List<DonationsItemDetailDTO> DonationsDetail,
		@JsonProperty("cf-turnstile-response") String turnstileToken) {
}
