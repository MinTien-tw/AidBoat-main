package com.example.AidLink.dto.otherDonations;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OtherDonationsItemDetailWithAccountDTO(
		String charityAccount,
		List<OtherDonationsItemDetailDTO> DonationsItemDetail,
		@JsonProperty("cf-turnstile-response") String turnstileToken) {
	
}
