package com.example.AidLink.service;

import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.example.AidLink.dto.level.LevelCreateDTO;
import com.example.AidLink.dto.level.LevelDTO;
import com.example.AidLink.dto.level.LevelUserDTO;
import com.example.AidLink.entity.Level;
import com.example.AidLink.entity.Users;
import com.example.AidLink.repository.DonationsItemsRepository;
import com.example.AidLink.repository.LevelRepository;
import com.example.AidLink.repository.OtherDonationsItemsRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class LevelService {

	@Autowired
	private LevelRepository levelRepo;

	@Autowired
	private DonationsItemsRepository donationsItemsRepo;

	@Autowired
	private OtherDonationsItemsRepository otherDonationsItemsRepo;

	public LevelUserDTO findReviewCountByUser(Users user) {
		Integer donationCountResult = donationsItemsRepo.findUniqueByReviewStatus(user);
		Integer otherDonationCountResult = otherDonationsItemsRepo.findUniqueByReviewStatus(user);
		int donationCount = (donationCountResult == null) ? 0 : donationCountResult;
		int otherDonationCount = (otherDonationCountResult == null) ? 0 : otherDonationCountResult;
		int totalCount = (donationCount + otherDonationCount);
		System.out.println("donationCount:" + donationCount);
		System.out.println("otherDonationCount:" + otherDonationCount);
		System.out.println("totalCount:" + totalCount);
		Level level = new Level();
		if (totalCount > 0) {
			List<Level> levelForCount = levelRepo.findHighestLevelForCount(totalCount);
			if (levelForCount.isEmpty()) {
				throw new NoSuchElementException("找不到符合條件的等級，請檢查 Level 表的設定。 Count: " + totalCount);
			}
			level = Optional.of(levelForCount.get(0)).get();
		} else { // 初始等級為0
			level = levelRepo.findByLv(1).get();
//			level = levelRepo.findById(1).get();

		}
		Integer nextId = level.getId() + 1;
		Integer nextMinReviewCount = levelRepo.findById(nextId).get().getReviewCount();

		return new LevelUserDTO(
				level.getId(), 
				level.getLv(),
				level.getName(), 
				level.getReviewCount(), 
				donationCount,
				otherDonationCount, 
				totalCount, nextMinReviewCount, 
				level.getContent(), 
				level.getIcon());
	}
	
	public List<LevelDTO> findAllLevel() {
		List<Level> allLevel = levelRepo.findAll();
		return	allLevel.stream().map(level->new LevelDTO(
				level.getId(),
				level.getLv(),
				level.getName(),
				level.getContent(),
				level.getReviewCount(),
				level.getIcon()))
			.collect(Collectors.toList());
		
	}
	
	// 後台新增等級
	@Transactional
	public Level createLevel(LevelCreateDTO dto,MultipartFile photo) {
		Level level = new Level();
		level.setLv(dto.lv());
		level.setName(dto.name());
		level.setContent(dto.content());
		level.setReviewCount(dto.reviewCount());
		
		if (photo != null && !photo.isEmpty()) {
			try {
				level.setIcon(photo.getBytes());
			} catch (IOException e) {
				throw new RuntimeException("無法讀取圖片檔案", e);
			}
		}
		
		return levelRepo.save(level);
	}
	
	// 後台修改等級
	@Transactional
	public Level updateLevel(Integer id,LevelCreateDTO dto,MultipartFile photo) {
		Level level = levelRepo.findById(id)
				.orElseThrow(()->
				new EntityNotFoundException("找不到 ID 為 " + id + " 的 level"));
		level.setLv(dto.lv());
		level.setName(dto.name());
		level.setContent(dto.content());
		level.setReviewCount(dto.reviewCount());
		
		if (photo!=null && !photo.isEmpty()) {
			try {
				level.setIcon(photo.getBytes());
			} catch (IOException e) {
				
				throw new RuntimeException("無法讀取圖片檔案", e);
			}
		}
		return level;
	}
	
	// 後台刪除等級
	@Transactional
	public void deleteLevel(Integer id) {
		Level level = levelRepo.findById(id)
				.orElseThrow(()->
				new EntityNotFoundException("找不到 ID 為 " + id + " 的 level"));
		levelRepo.delete(level);
	}
}
