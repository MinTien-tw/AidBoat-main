package com.example.AidLink.repository;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

import com.example.AidLink.entity.Donations;
import com.example.AidLink.entity.Users;

public interface DonationsRepository extends JpaRepository<Donations, Integer>{
	List<Donations> findByUserAndDonationType(Users user, Integer type);
	
	//======================================下面是舊框架
	List<Donations> findDonationsByUserAndDonationType(
			@Param("user") Users user, 
			@Param("type") Integer type);
}
