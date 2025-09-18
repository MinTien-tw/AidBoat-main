package com.example.AidLink.service;

import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.example.AidLink.dto.donations.DonationsDTO;
import com.example.AidLink.dto.donations.DonationsResponseDTO;
import com.example.AidLink.dto.otherDonations.OtherDonationsItemDetailDTO;
import com.example.AidLink.entity.Donations;
import com.example.AidLink.entity.DonationsItems;
import com.example.AidLink.entity.OtherDonationsItems;
import com.example.AidLink.entity.Users;
import com.example.AidLink.repository.DonationsItemsRepository;
import com.example.AidLink.repository.DonationsRepository;
import com.example.AidLink.repository.OtherDonationsItemsRepository;

import jakarta.transaction.Transactional;

@Service
public class DonationsService {

	@Autowired
	private DonationsRepository donationsRepo;

	@Autowired
	private OtherDonationsItemsRepository otherDonationsItemsRepo;
	
	@Autowired
	private DonationsItemsRepository donationsItemsRepo;

	@Autowired
	private UsersService usersService;

	public List<Donations> findDonationsDetail(Integer type) {
		Users user = usersService.findUsersByAccount("user");
		return donationsRepo.findByUserAndDonationType(user, type);

	}
	

	// ==================

	@Transactional
	public Donations addDonation(Donations donations) {
		return donationsRepo.save(donations);
	}

	/**
	 * 解析出 user 後再跟 type 呼叫 donationsRepo 的 findDonationsByUserAndDonationType 方法 做
	 * select (要重寫)
	 * 
	 * @param account
	 * @param type
	 * @return
	 */
	public DonationsResponseDTO findOtherDonations(Users user,Integer type) {
		List<Donations> donations = donationsRepo.findDonationsByUserAndDonationType(user, type);
		// 先運算是否為空
		if(donations == null || donations.isEmpty()) {
			DonationsResponseDTO dto = new DonationsResponseDTO();
			dto.setList(new ArrayList<>());
			dto.setTotalCount(0);
			return dto;
		}
		// 一次取得所有主單對應的子項目查詢
		List<OtherDonationsItems> allChildDetails = otherDonationsItemsRepo.findByDonationsIn(donations);
		// 子項目依父項目ID分組成一個map，key為父ID value為子項目集合的list
		Map<Integer, List<OtherDonationsItems>> detailMap = allChildDetails.stream().collect(Collectors.groupingBy(detail->detail.getDonations().getId()));

			// 主單列表
			List<DonationsDTO> collect = donations.stream().map(entity -> {
				DonationsDTO donationsDTO = new DonationsDTO();
				donationsDTO.setId(entity.getId());
				donationsDTO.setUser(entity.getUser());
				donationsDTO.setDonationType(entity.getDonationType());
				donationsDTO.setContinentTime(entity.getContinentTime());
				// 舊版的日期設定
				Date continentTime = entity.getContinentTime();
				Calendar instance = Calendar.getInstance();
				instance.setTime(continentTime);
				instance.add(Calendar.DATE, 7);
				Date time = instance.getTime();
				donationsDTO.setDeteline(time);
				// 從map中取主單對應的子項目列表
				List<OtherDonationsItems> childDetails = detailMap.getOrDefault(entity.getId(), new ArrayList<>());
				// 執行輔助方法計算總和狀態
				String strStatus = strOtherStatus(childDetails);
				donationsDTO.setAggregatedStatus(strStatus);
				
				return donationsDTO;
			}).collect(Collectors.toList());
			
			DonationsResponseDTO finalDto = new DonationsResponseDTO();
			finalDto.setList(collect);
			finalDto.setTotalCount(collect.size());
			return finalDto;
			
	}
	public DonationsResponseDTO findDonations(Users user,Integer type) {
		List<Donations> donations = donationsRepo.findDonationsByUserAndDonationType(user, type);
		// 先運算是否為空
		if(donations == null || donations.isEmpty()) {
			DonationsResponseDTO dto = new DonationsResponseDTO();
			dto.setList(new ArrayList<>());
			dto.setTotalCount(0);
			return dto;
		}
		// 一次取得所有主單對應的子項目查詢
		List<DonationsItems> allChildDetails = donationsItemsRepo.findByDonationsIn(donations);
		// 子項目依父項目ID分組成一個map，key為父ID value為子項目集合的list
		Map<Integer, List<DonationsItems>> detailMap = allChildDetails.stream().collect(Collectors.groupingBy(detail->detail.getDonations().getId()));
		
		// 主單列表
		List<DonationsDTO> collect = donations.stream().map(entity -> {
			DonationsDTO donationsDTO = new DonationsDTO();
			donationsDTO.setId(entity.getId());
			donationsDTO.setUser(entity.getUser());
			donationsDTO.setDonationType(entity.getDonationType());
			donationsDTO.setContinentTime(entity.getContinentTime());
			// 舊版的日期設定
			Date continentTime = entity.getContinentTime();
			Calendar instance = Calendar.getInstance();
			instance.setTime(continentTime);
			instance.add(Calendar.DATE, 7);
			Date time = instance.getTime();
			donationsDTO.setDeteline(time);
			// 從map中取主單對應的子項目列表
			List<DonationsItems> childDetails = detailMap.getOrDefault(entity.getId(), new ArrayList<>());
			// 執行輔助方法計算總和狀態
			String strStatus = strStatus(childDetails);
			donationsDTO.setAggregatedStatus(strStatus);
			
			return donationsDTO;
		}).collect(Collectors.toList());
		
		DonationsResponseDTO finalDto = new DonationsResponseDTO();
		finalDto.setList(collect);
		finalDto.setTotalCount(collect.size());
		return finalDto;
		
	}

	public void deleteDonations(Integer donationsId) {
		donationsRepo.deleteById(donationsId);
	}
	
	// 輔助方法
	private String strOtherStatus(List<OtherDonationsItems> details) {
		if(details == null || details.isEmpty()) {
			return "無資料";
		}
		
		boolean isPending = details.stream().anyMatch(d->d.getReviewStatus() == 0);	
		if (isPending) {
			return "審核中";
		}
		
		return "已完成審核，請前往查看結果。";
	}
	
	// 輔助方法
	private String strStatus(List<DonationsItems> details) {
		if(details == null || details.isEmpty()) {
			return "無資料";
		}
		
		boolean isPending = details.stream().anyMatch(d->d.getReviewStatus() == 0);	
		if (isPending) {
			return "審核中";
		}
		
		return "已完成審核，請前往查看結果。";
	}
	
	// ===================處理捐贈訂單頭
	public Integer createDonationHeader(Users user, Integer type) {
		Donations donations = new Donations();
		donations.setUser(user);
		donations.setDonationType(type);

		Donations save = donationsRepo.save(donations);
		return save.getId(); // 回傳生成的 ID
	}

	public OtherDonationsItems addOtherDonationItem(Integer donationHeaderId,Users userByCharity,OtherDonationsItemDetailDTO itemDTO,
			MultipartFile photo) {
		// 根據 ID 找到 DonationHeader
		Optional<Donations> optionalHeader = donationsRepo.findById(donationHeaderId);
		if (!optionalHeader.isPresent()) {
			throw new IllegalArgumentException("找不到 ID 為 " + donationHeaderId + " 的捐贈訂單頭");
		}
		Donations header = optionalHeader.get();

		// 創建 OtherDonationItem Entity
		OtherDonationsItems item = new OtherDonationsItems();
		item.setDonations(header);
		item.setUser(userByCharity);
		item.setOtherItem(itemDTO.otherItem());
		item.setQuantity(itemDTO.quantity());
		item.setUnit(itemDTO.unit());
		item.setReviewStatus(0);

		Date date = new Date();
		Instant instant = date.toInstant();
		Instant addTime = instant.plus(7, ChronoUnit.DAYS);
		Date deadline = Date.from(addTime);
		item.setReviewDeadline(deadline);

		// 處理圖片
		if (photo != null && !photo.isEmpty()) {
			try {
				item.setPhoto(photo.getBytes());
			} catch (IOException e) {
				throw new RuntimeException("無法讀取圖片檔案", e);
			}
		}

		// 儲存明細項目
		return otherDonationsItemsRepo.save(item);
	}

}
