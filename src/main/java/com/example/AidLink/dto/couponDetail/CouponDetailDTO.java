package com.example.AidLink.dto.couponDetail;

import java.time.LocalDate;



public record CouponDetailDTO(
		Integer id,
//		Users users,
		CouponInfoDTO couponInfoDTO,
		LocalDate createdAt,
		LocalDate usedAt,
		Integer status,
		Integer usePostalCode) {

}
