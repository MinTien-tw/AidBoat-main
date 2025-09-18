package com.example.AidLink.controller.frontend;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.AidLink.dto.couponDetail.CouponDetailDTO;
import com.example.AidLink.dto.couponDetail.CouponDetailResponseDTO;
import com.example.AidLink.dto.couponDetail.CouponDetailUpdateDTO;
import com.example.AidLink.entity.Users;
import com.example.AidLink.service.CouponDetailService;
import com.example.AidLink.service.UsersService;

import jakarta.servlet.http.HttpServletRequest;
@RestController
@RequestMapping("/user/couponDetail")
public class FrontendCouponDetailController {
	@Autowired
	private CouponDetailService couponDetailService;
	
	@Autowired
	private UsersService usersService;
	
	@GetMapping
	public CouponDetailResponseDTO findByUser(HttpServletRequest request) {
		UUID id = UUID.fromString((String)request.getAttribute("id"));
		Optional<Users> users = usersService.findUserById(id);
		Users user = users.get();
		try {
			List<CouponDetailDTO> couponDetail = couponDetailService.findByUser(user);
			return new CouponDetailResponseDTO(couponDetail,true,"查詢成功，共有"+couponDetail.size()+"筆資料");
		} catch (Exception e) {
			return new CouponDetailResponseDTO(null,false,"查詢失敗：" + e.getMessage());

		}
	}
	
	@PutMapping("/{id}")
	public CouponDetailResponseDTO updateStatusByUser(@PathVariable("id") Integer couponDetailId,
			@RequestBody CouponDetailUpdateDTO dto,
			HttpServletRequest request) {
		UUID id = UUID.fromString((String)request.getAttribute("id"));
		Optional<Users> users = usersService.findUserById(id);
		Users user = users.get();

		try {
			couponDetailService.updateStatusByUser(couponDetailId, dto.usePostalCode(), user);
			return new CouponDetailResponseDTO(null,true,"核銷成功");
		} catch (Exception e) {
			return new CouponDetailResponseDTO(null,false,"核銷失敗:"+e.getMessage());
		}
		
	}
}
