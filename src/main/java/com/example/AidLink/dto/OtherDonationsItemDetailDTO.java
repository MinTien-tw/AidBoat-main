package com.example.AidLink.dto;

import java.util.Date;

public record OtherDonationsItemDetailDTO(
		String otherItem,
		Integer quantity,
		String unit,
		Integer id,
		Date continentTime
		
		// 先保留，這裡加上需要在對應的@Query 註解加上自訂的 JPQL
//		byte[] photo,
//		Integer reviewStatus,
//		String reviewOpinion
//		Date reviewDeadline,
//		Date reviewAt,
//		String distributeStatus,
//		String feedback,
//		byte[] feedbackPhoto
		
		) {
	
}
