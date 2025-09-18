package com.example.AidLink.service;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.example.AidLink.dto.coupon.CouponCreateDTO;
import com.example.AidLink.entity.Coupon;
import com.example.AidLink.entity.Level;
import com.example.AidLink.repository.CouponRepository;
import com.example.AidLink.repository.LevelRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class CouponService {
	@Autowired
	private CouponRepository couponRepo;

	@Autowired
	private LevelRepository levelRepo;
	
	// 後臺查詢優惠券
	public List<CouponCreateDTO> findAllCoupon(){
		List<Coupon> allCoupon = couponRepo.findAll();
		return	allCoupon.stream().map(coupon -> new CouponCreateDTO(
					coupon.getId(), 
					coupon.getName(), 
					coupon.getContent(),
					coupon.getType(), 
					coupon.getLevel().getLv(),
					coupon.getLocation(),
					coupon.getNotes(),
					coupon.getPhoto(), 
					coupon.getCreatedAt(),
					coupon.getExpiryAt()
					))
				.collect(Collectors.toList());
	}

	// 後台新增優惠券
	@Transactional
	public Coupon createCoupon(CouponCreateDTO dto, MultipartFile photo) {
		Coupon coupon = new Coupon();
		coupon.setName(dto.name());
		coupon.setContent(dto.content());
		coupon.setLocation(dto.location());
		coupon.setNotes(dto.notes());
		coupon.setCreatedAt(new Date());
		coupon.setType(dto.type());
		coupon.setExpiryAt(dto.expiryAt());
		
		System.out.println(dto.lv());
		Level level = levelRepo.findById(dto.lv())
					.orElseThrow(() -> new EntityNotFoundException
					("找不到 ID 為 " + dto.couponId() + " 的 Level"));

		coupon.setLevel(level);
		
		if (photo != null && !photo.isEmpty()) {
			try {
				coupon.setPhoto(photo.getBytes());
			} catch (IOException e) {
				throw new RuntimeException("無法讀取圖片檔案", e);
			}
		}
		return couponRepo.save(coupon);
	}

	// 後台修改優惠券
	@Transactional
	public Coupon updateCoupon(Integer couponId, CouponCreateDTO dto, MultipartFile photo) {
		
		Coupon coupon = couponRepo.findById(couponId)
				.orElseThrow(() -> 
				new EntityNotFoundException
				("找不到 ID 為 " + couponId + " 的 Coupon"));

		Level level = levelRepo.findByLv(dto.lv())
				.orElseThrow(()->
				new EntityNotFoundException
				("找不到等級"));
		System.out.println("================");
		System.out.println(dto.lv());
			coupon.setName(dto.name());
			coupon.setContent(dto.content());
			coupon.setType(dto.type());
			coupon.setLocation(dto.location());
			coupon.setNotes(dto.notes());
			coupon.setExpiryAt(dto.expiryAt());
			coupon.setLevel(level);
		
		if (photo != null && !photo.isEmpty()) {
			try {
				byte[] photoBytes = photo.getBytes();
				coupon.setPhoto(photoBytes);
			} catch (IOException e) {
				// 拋出例外以觸發交易復原
				throw new RuntimeException("無法讀取圖片檔案", e);
			}
		}
		return coupon;
	}

	// 後台刪除優惠券
	@Transactional
	public void deleteCouponById(Integer couponId) {
		Coupon coupon = couponRepo.findById(couponId)
				.orElseThrow(()-> 
				new EntityNotFoundException
				("找不到 ID 為 " + couponId + " 的 Coupon"));
		couponRepo.delete(coupon);
	}
}
