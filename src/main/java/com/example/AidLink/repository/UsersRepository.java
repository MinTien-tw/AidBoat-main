package com.example.AidLink.repository;


import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.AidLink.entity.Users;

@Repository
public interface UsersRepository extends JpaRepository<Users, UUID>{

	Users findByaccount(String account); 
	
	List<Users> findByrole(String role);
	
}
