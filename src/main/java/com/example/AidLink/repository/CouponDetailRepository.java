package com.example.AidLink.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.AidLink.entity.CouponDetail;
import com.example.AidLink.entity.Users;

public interface CouponDetailRepository extends JpaRepository<CouponDetail, Integer> {
	
	@Query("SELECT CASE WHEN COUNT(cd) > 0 THEN TRUE ELSE FALSE END " + // 如果計數>0就回傳true
		       "FROM CouponDetail cd " +
		       "WHERE cd.users.id = :userId " +
		       "AND cd.coupon.id = :couponId " +
		       "AND cd.createdAt >= :startDate AND cd.createdAt <= :endDate") // <-- 關鍵的時間範圍檢查
	boolean existsForUserInMonth(
		    @Param("userId") UUID userId, 
		    @Param("couponId") Integer couponId, 
		    @Param("startDate") LocalDate startDate, 
		    @Param("endDate") LocalDate endDate
		);
	
	List<CouponDetail> findByUsers(Users user);
	
	Optional<CouponDetail> findByUsersAndId(Users users, Integer id);
	

}
