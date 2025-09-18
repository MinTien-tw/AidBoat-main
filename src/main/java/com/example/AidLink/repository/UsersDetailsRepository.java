package com.example.AidLink.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.AidLink.entity.UsersDetail;

public interface UsersDetailsRepository extends JpaRepository<UsersDetail, UUID> {

}
