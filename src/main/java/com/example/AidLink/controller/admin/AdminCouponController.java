package com.example.AidLink.controller.admin;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.AidLink.dto.coupon.CouponCreateDTO;
import com.example.AidLink.dto.coupon.CouponResponseDTO;
import com.example.AidLink.service.CouponService;
import com.example.AidLink.service.LevelService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
//@RequestMapping("/charity/Coupon")
@RequestMapping("/admin/coupon")
public class AdminCouponController {

	@Autowired
	private CouponService couponService;

	@Autowired
	private LevelService levelService;
	
	@GetMapping("")
	public CouponResponseDTO findAllCoupon() {
		CouponResponseDTO responseDTO = new CouponResponseDTO();
		List<CouponCreateDTO> allCoupon = couponService.findAllCoupon();
		
		responseDTO.setList(allCoupon);
		responseDTO.setSuccess(true);
		responseDTO.setMessage("查詢成功");
		return responseDTO;
	}


	// 視情況改成批次新增
	@PostMapping("/add")
	public CouponResponseDTO createCoupon(@RequestPart("json") CouponCreateDTO CouponCreateDTO,
			@RequestPart(value = "photo", required = false) MultipartFile photo) {
		CouponResponseDTO responseDTO = new CouponResponseDTO();
		try {
			if (CouponCreateDTO != null) {
				couponService.createCoupon(CouponCreateDTO, photo);
				responseDTO.setSuccess(true);
				responseDTO.setMessage("優惠券提交成功");
			}

		} catch (Exception e) {
			responseDTO.setSuccess(false);
			responseDTO.setMessage("提交過程中發生錯誤: " + e.getMessage());
		}
		return responseDTO;
	}

	@PutMapping("/{id}")
	public CouponResponseDTO updateCoupon(@PathVariable("id") Integer id, 
			@RequestPart("json") CouponCreateDTO CouponCreateDTO,
			@RequestPart(value = "photo", required = false) MultipartFile photo) {
		CouponResponseDTO responseDTO = new CouponResponseDTO();
		try {
			if (CouponCreateDTO != null) {
				couponService.updateCoupon(id, CouponCreateDTO, photo);
				responseDTO.setSuccess(true);
				responseDTO.setMessage("優惠券修改成功");
			}

		} catch (Exception e) {
			responseDTO.setSuccess(false);
			responseDTO.setMessage("修改過程中發生錯誤: " + e.getMessage());
		}
		return responseDTO;
	}
	
	
	@GetMapping("/delete/{id}")
	public CouponResponseDTO deleteCouponById(@PathVariable("id") Integer couponId) {
		CouponResponseDTO responseDTO = new CouponResponseDTO();
		try {
			couponService.deleteCouponById(couponId);
			responseDTO.setSuccess(true);
			responseDTO.setMessage("優惠券刪除成功");
			return responseDTO;

		} catch (Exception e) {
			responseDTO.setSuccess(false);
			responseDTO.setMessage("刪除過程中發生錯誤: " + e.getMessage());
			return responseDTO;
		}

	}

}
