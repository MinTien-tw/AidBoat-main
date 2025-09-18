package com.example.AidLink.service;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.AidLink.dto.distribution.WaitingDistributionDTO;
import com.example.AidLink.dto.donationsItem.DonationsItemDetailDTO;
import com.example.AidLink.dto.otherDonations.OtherDonationsItemDetailDTO;
import com.example.AidLink.dto.distribution.FindAllWaitReviewDTO;
import com.example.AidLink.entity.DemandItems;
import com.example.AidLink.entity.Demands;
import com.example.AidLink.entity.Donations;
import com.example.AidLink.entity.DonationsItems;
import com.example.AidLink.repository.DemandItemsRepository;
import com.example.AidLink.repository.DemandsRepository;
import com.example.AidLink.repository.DonationsItemsRepository;
import com.example.AidLink.repository.DonationsRepository;

import jakarta.transaction.Transactional;

@Service
public class DonationsItemService {
	@Autowired
	private DonationsItemsRepository donationsItemsRepo;

	@Autowired
	private DemandItemsRepository demandItemsRepository;

	@Autowired
	private DonationsRepository donationsRepo;

	@Autowired
	private DemandsRepository demandsRepo;

	@Transactional
	public DonationsItems addDonationItem(DonationsItems donationItem) {
		donationItem.setReviewDeadline(
				Date.from(LocalDate.now().plusDays(7).atStartOfDay(ZoneId.systemDefault()).toInstant()));
		return donationsItemsRepo.save(donationItem);
	}

	// 雨林新做
	@Transactional
	public DonationsItems addDonationItemNew(Integer donationHeaderId, DonationsItemDetailDTO itemDTO,
			MultipartFile photo) {
		// 根據 ID 找到 DonationHeader
		Optional<Donations> optionalHeader = donationsRepo.findById(donationHeaderId);
		if (!optionalHeader.isPresent()) {
			throw new IllegalArgumentException("找不到 ID 為 " + donationHeaderId + " 的捐贈訂單頭");
		}
		Donations header = optionalHeader.get();
		// 創建 DonationItems Entity
		DonationsItems item = new DonationsItems();

		item.setDonations(header);

		// 處理如何取demandItem
		List<DemandItems> byDemandIdAndItemId = demandItemsRepository.findByDemandIdAndItemId(itemDTO.demandId(),
				itemDTO.demandItemId());

		if (byDemandIdAndItemId.size() == 1) {
			for (DemandItems demandItems : byDemandIdAndItemId) {
				item.setDemandItem(demandItems);
			}
		}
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

		return donationsItemsRepo.save(item);
	}

	public List<FindAllWaitReviewDTO> findDonationsItemsByReviewStatus(Integer reviewStatus, UUID charityId) {
		if (reviewStatus == 0) {
			List<DonationsItems> donationsItemList = donationsItemsRepo.findByReviewStatus(charityId);
			List<FindAllWaitReviewDTO> list = new ArrayList<>();
			if (!donationsItemList.isEmpty() && donationsItemList != null) {
				for (DonationsItems donationsItems : donationsItemList) {
					FindAllWaitReviewDTO findAllWaitReviewDTO = new FindAllWaitReviewDTO();
					findAllWaitReviewDTO.setId(donationsItems.getId());
					findAllWaitReviewDTO.setDemandName(donationsItems.getDemandItem().getDemands().getTitle());
					findAllWaitReviewDTO
							.setUserAccount(donationsItems.getDonations().getUser().getUsersDetail().getFullname());
					findAllWaitReviewDTO.setDemandItem(donationsItems.getDemandItem().getItem().getName());
					findAllWaitReviewDTO.setQuantity(donationsItems.getQuantity());
					findAllWaitReviewDTO.setUnit(donationsItems.getUnit());
					findAllWaitReviewDTO.setPhoto(donationsItems.getPhoto());
					list.add(findAllWaitReviewDTO);
				}
				return list;
			}
		} else {
			List<FindAllWaitReviewDTO> list = new ArrayList<>();
			List<DonationsItems> donationsItemList = donationsItemsRepo.findByNoReviewStatus(charityId);
			if (!donationsItemList.isEmpty() && donationsItemList != null) {
				for (DonationsItems donationsItems : donationsItemList) {
					FindAllWaitReviewDTO findAllWaitReviewDTO = new FindAllWaitReviewDTO();
					findAllWaitReviewDTO.setId(donationsItems.getId());
					findAllWaitReviewDTO.setDemandName(donationsItems.getDemandItem().getDemands().getTitle());
					findAllWaitReviewDTO
							.setUserAccount(donationsItems.getDonations().getUser().getUsersDetail().getFullname());
					findAllWaitReviewDTO.setDemandItem(donationsItems.getDemandItem().getItem().getName());
					findAllWaitReviewDTO.setQuantity(donationsItems.getQuantity());
					findAllWaitReviewDTO.setUnit(donationsItems.getUnit());
					findAllWaitReviewDTO.setPhoto(donationsItems.getPhoto());
					findAllWaitReviewDTO.setOpinion(donationsItems.getReviewOpinion());
					if (donationsItems.getReviewStatus() == 1) {
						findAllWaitReviewDTO.setReview("審核通過");
					} else {
						findAllWaitReviewDTO.setReview("審核駁回");
					}
					list.add(findAllWaitReviewDTO);
				}
			}
			return list;
		}
		return null;
	}

	public Optional<DonationsItems> findById(Integer id) {
		return donationsItemsRepo.findById(id);
	}

	@Transactional
	public DonationsItems updateByDonationsItems(DonationsItems donationsItems) {
		return donationsItemsRepo.save(donationsItems);
	}

	public List<WaitingDistributionDTO> findDonationWithDistribution(UUID charityId) {
		List<Demands> doneList = demandsRepo.findByDone(true);
		List<WaitingDistributionDTO> list = new ArrayList<>();
		if (!doneList.isEmpty() && doneList != null) {
			for (Demands demand : doneList) {
				if (demand.getUser().getId().equals(charityId)) {
					WaitingDistributionDTO distributionDTO = new WaitingDistributionDTO();
					distributionDTO.setId(demand.getId());
					distributionDTO.setDemandName(demand.getTitle());
					distributionDTO.setDistributionStatus(demand.getDistributionStatus());
					list.add(distributionDTO);
				}
			}
			return list;
		}
		return null;
	}

	public List<DemandItems> findByDemandIdAndItemId(Integer demandId, Integer itemId) {
		return demandItemsRepository.findByDemandIdAndItemId(demandId, itemId);
	}

	public List<DonationsItems> findDonationsDetail(Integer donationsId) {
		List<DonationsItems> itemsByDonationsId = donationsItemsRepo.findByDonationsId(donationsId);
		return itemsByDonationsId;

	}

	public void deleteDetail(Integer donationsItemID) {
		donationsItemsRepo.deleteById(donationsItemID);
	}

	@Transactional
	public Optional<DonationsItems> updateDetail(Integer donationsItemID, OtherDonationsItemDetailDTO dto,
			MultipartFile photo) {
		try {
			byte[] photoBytes = photo.getBytes();

			Optional<DonationsItems> optional = donationsItemsRepo.findById(donationsItemID);
			if (optional.isPresent()) {
				DonationsItems donationsItems = optional.get();

				donationsItems.setQuantity(dto.quantity());
				donationsItems.setPhoto(photoBytes);
				return optional;
			}

		} catch (IOException e) {
			e.printStackTrace();
		}
		return null;
	}

	public List<DemandItems> findByDemandId(Integer demandId) {
		return demandItemsRepository.findByDemandId(demandId);
	}
	
	public List<UUID> findDistinctUserIdsByDemandId(Integer demandId) {
		return donationsItemsRepo.findDistinctUserIdsByDemandId(demandId);
	}
}
