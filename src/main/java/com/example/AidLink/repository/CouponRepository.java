package com.example.AidLink.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.AidLink.entity.Coupon;
import com.example.AidLink.entity.Level;

import java.util.List;


public interface CouponRepository extends JpaRepository<Coupon, Integer> {
	
	List<Coupon> findByLevelAndType(Level level,int type); 
	
	
}
