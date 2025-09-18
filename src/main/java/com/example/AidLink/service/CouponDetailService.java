package com.example.AidLink.service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.AidLink.dto.couponDetail.CouponDetailDTO;
import com.example.AidLink.dto.couponDetail.CouponInfoDTO;
import com.example.AidLink.dto.level.LevelUserDTO;
import com.example.AidLink.entity.Coupon;
import com.example.AidLink.entity.CouponDetail;
import com.example.AidLink.entity.Level;
import com.example.AidLink.entity.Users;
import com.example.AidLink.repository.CouponDetailRepository;
import com.example.AidLink.repository.CouponRepository;
import com.example.AidLink.repository.LevelRepository;
import com.example.AidLink.repository.UsersRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class CouponDetailService {
	@Autowired
	private CouponRepository couponRepo;
	
	@Autowired
	private CouponDetailRepository couponDetailRepo;
	
	@Autowired
	private LevelRepository levelRepo;
	
	@Autowired
	private UsersRepository usersRepo;
	
	@Autowired
	private LevelService levelService;
	
	
	// 執行定時發放優惠券功能
	@Scheduled(cron = "0 0 3 1 * ?")
	public void runMonthlySchedule() {
			this.executeIssuanceLogic();
	}
	
	// 手動發放優惠券功能
	@Transactional	
	public void executeIssuanceLogic() {	
		// 獲取時間
		YearMonth currentMonth = YearMonth.now();
		LocalDate startOfMonth = currentMonth.atDay(1);
		LocalDate endOfMonth  = currentMonth.atEndOfMonth();
		
		
		List<CouponDetail> couponDetailArr = new ArrayList<>();
		List<Users> Users = usersRepo.findByrole("USER");
		for (Users user : Users) {
			LevelUserDTO levelUserDTO = levelService.findReviewCountByUser(user);
			Integer lv = levelUserDTO.lv();
			
			Level level = levelRepo.findByLv(lv)
								   .orElseThrow(()->
								   	new EntityNotFoundException("找不到 lv 為 " + lv + " 的 level"));
			
			// 尋找使用者對應等級的有效優惠券(這裡有對資料庫效能優化的改進空間-效能上的 N+1 查詢問題)
			List<Coupon> coupon = couponRepo.findByLevelAndType(level,1);
			
			for (Coupon cp : coupon) {
				boolean alreadyIssued = couponDetailRepo.existsForUserInMonth(
		                user.getId(), cp.getId(), startOfMonth, endOfMonth
		            );
				
				if(!alreadyIssued) {
					CouponDetail couponDetail = new CouponDetail();
					couponDetail.setCoupon(cp);
					couponDetail.setCreatedAt(LocalDate.now());
					couponDetail.setStatus(0);
					couponDetail.setUsers(user);
					couponDetailArr.add(couponDetail);
				}
			}
		}
		couponDetailRepo.saveAll(couponDetailArr);
	}
	
	public List<CouponDetailDTO> findByUser(Users user) {
		List<CouponDetail> couponDetail = couponDetailRepo.findByUsers(user);
		List<CouponDetailDTO> couponDetailDTO = new ArrayList<>();
		for (CouponDetail cp : couponDetail) {
			// couponInfoDTO 有可能會有 NullPointerException (未來要增加防呆)
			CouponInfoDTO couponInfoDTO = new CouponInfoDTO(
					cp.getCoupon().getLevel().getLv(),
					cp.getCoupon().getName(),
					cp.getCoupon().getContent(),
					cp.getCoupon().getLocation(),
					cp.getCoupon().getNotes(),
					cp.getCoupon().getPhoto(),
					cp.getCoupon().getCreatedAt(),
					cp.getCoupon().getExpiryAt());
			couponDetailDTO.add(
					new CouponDetailDTO(
							cp.getId(),
							couponInfoDTO,
							cp.getCreatedAt(),
							cp.getUsedAt(),
							cp.getStatus(),
							cp.getUsePostalCode()
							)
					);
		}
		return couponDetailDTO;
	}
	
	@Transactional
	public CouponDetail updateStatusByUser(Integer couponDetailId,Integer postalCode,Users user) {
		CouponDetail couponDetail = couponDetailRepo.findByUsersAndId(user, couponDetailId)
				.orElseThrow(()->new EntityNotFoundException
				("該使用者找不到 ID 為 " + couponDetailId + " 的 couponDetail"));
		// 防呆
		if (couponDetail.getStatus() != 0) { 
	        throw new IllegalStateException("此優惠券已被使用或已失效");
	    }
	    if (new Date().after(couponDetail.getCoupon().getExpiryAt())) {
	        throw new IllegalStateException("此優惠券已過期");
	    }

		couponDetail.setStatus(1);
		couponDetail.setUsePostalCode(postalCode);
		couponDetail.setUsedAt(LocalDate.now());
		return couponDetailRepo.save(couponDetail);
	}
	
}
