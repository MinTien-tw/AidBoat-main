package com.example.AidLink.dto.donationsItem;


public record DonationsItemDetailDTO(
		Integer demandId,
//		DemandItems demandItem,
		Integer demandItemId,
		Integer quantity,
		String unit,
		byte[] photo,
//		Date continentTime,
		String reviewOpinion,
		Integer reviewStatus

		) {
	
}
