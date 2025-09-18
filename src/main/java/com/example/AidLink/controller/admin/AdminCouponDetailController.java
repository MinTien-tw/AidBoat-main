package com.example.AidLink.controller.admin;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.AidLink.dto.couponDetail.CouponDetailResponseDTO;
import com.example.AidLink.service.CouponDetailService;
import com.example.AidLink.service.UsersService;


import org.springframework.web.bind.annotation.PostMapping;



@RestController
@RequestMapping("/admin/couponDetail")
public class AdminCouponDetailController {
	
	@Autowired
	private CouponDetailService couponDetailService;
	
	@Autowired
	private UsersService usersService;
	
	@PostMapping("/add")
	public CouponDetailResponseDTO createCouponDetail() {
		try {
			couponDetailService.executeIssuanceLogic();
			return new CouponDetailResponseDTO(null,true,"手動觸發每月優惠券發放成功！");
		} catch (Exception e) {
			return new CouponDetailResponseDTO(null,false,"任務執行失敗：" + e.getMessage());
		}
	}
	

}
