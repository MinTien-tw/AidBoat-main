package com.example.AidLink.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.AidLink.entity.Level;

public interface LevelRepository extends JpaRepository<Level, Integer> {
	@Query("SELECT l FROM Level l WHERE l.reviewCount <= :count ORDER BY l.reviewCount DESC")
	List<Level> findHighestLevelForCount(int count);
	
	Optional<Level> findByLv(int lv);
}
