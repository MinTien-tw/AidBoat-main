package com.example.AidLink.dto.level;

public record LevelUserDTO(
		Integer id,
		Integer lv,
	    String name,
	    Integer minReviewCount,
	    Integer donationCount,
	    Integer otherDonationCount,
	    Integer currentReviewCount,
	    Integer nextMinReviewCount,
	    String content,
	    byte[] icon) {
}
