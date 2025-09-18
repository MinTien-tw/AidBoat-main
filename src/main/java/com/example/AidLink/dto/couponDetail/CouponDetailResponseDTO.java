package com.example.AidLink.dto.couponDetail;

import java.util.List;


public record CouponDetailResponseDTO(
		List<CouponDetailDTO> list,
		Boolean success,
		String message) {

}
