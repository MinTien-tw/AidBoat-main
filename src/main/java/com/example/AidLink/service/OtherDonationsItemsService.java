package com.example.AidLink.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.example.AidLink.dto.distribution.FindAllWaitReviewDTO;
import com.example.AidLink.dto.otherDonations.OtherDonationsItemDetailDTO;
import com.example.AidLink.entity.OtherDonationsItems;
import com.example.AidLink.repository.OtherDonationsItemsRepository;

@Service
public class OtherDonationsItemsService {

	@Autowired
	private OtherDonationsItemsRepository otherDonationsItemsRepo;

	public List<OtherDonationsItems> findOtherDonationsDetails(Integer donationsId) {

		List<OtherDonationsItems> itemsByDonationsId = otherDonationsItemsRepo.findByDonationsId(donationsId);
		return itemsByDonationsId;
	}

	public List<FindAllWaitReviewDTO> findOtherDonationsItemsByReviewStatus(Integer reviewStatus) {
		if (reviewStatus == 0) {
			List<OtherDonationsItems> donationsItemList = otherDonationsItemsRepo.findByReviewStatus(reviewStatus);
			List<FindAllWaitReviewDTO> list = new ArrayList<>();
			if (!donationsItemList.isEmpty() && donationsItemList != null) {
				for (OtherDonationsItems donationsItems : donationsItemList) {
					FindAllWaitReviewDTO findAllWaitReviewDTO = new FindAllWaitReviewDTO();
					findAllWaitReviewDTO.setId(donationsItems.getId());
					findAllWaitReviewDTO
							.setUserAccount(donationsItems.getDonations().getUser().getUsersDetail().getFullname());
					findAllWaitReviewDTO.setDemandItem(donationsItems.getOtherItem());
					findAllWaitReviewDTO.setQuantity(donationsItems.getQuantity());
					findAllWaitReviewDTO.setUnit(donationsItems.getUnit());
					findAllWaitReviewDTO.setPhoto(donationsItems.getPhoto());
					list.add(findAllWaitReviewDTO);
				}
				return list;
			}
		} else {
			List<OtherDonationsItems> donationsItemList = otherDonationsItemsRepo.findByNoReviewStatus();
			List<FindAllWaitReviewDTO> list = new ArrayList<>();
			if (!donationsItemList.isEmpty() && donationsItemList != null) {
				for (OtherDonationsItems donationsItems : donationsItemList) {
					FindAllWaitReviewDTO findAllWaitReviewDTO = new FindAllWaitReviewDTO();
					findAllWaitReviewDTO.setId(donationsItems.getId());
					findAllWaitReviewDTO
							.setUserAccount(donationsItems.getDonations().getUser().getUsersDetail().getFullname());
					findAllWaitReviewDTO.setDemandItem(donationsItems.getOtherItem());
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
				return list;
			}
		}
		return null;
	}

	public Optional<OtherDonationsItems> findByDonationsItemID(Integer donationsItemId) {
//		JSONObject jsonObj = new JSONObject(json);
//		if (jsonObj.isEmpty() || jsonObj.isNull("donationsItemId")) {
//			return null;
//		}
//		Integer donationsItemId =jsonObj.getInt("donationsItemId");

		Optional<OtherDonationsItems> optional = otherDonationsItemsRepo.findById(donationsItemId);

		return optional;
	}

	@Transactional
	public Optional<OtherDonationsItems> updateDetail(Integer donationsItemID, OtherDonationsItemDetailDTO dto,
			MultipartFile photo) {
		try {
			byte[] photoBytes = photo.getBytes();

			// 處理null 的部分 待增加防呆
//		(jsonObj.isEmpty() || otherItem == null || quantity == null || unit == null) 

			Optional<OtherDonationsItems> optional = otherDonationsItemsRepo.findById(donationsItemID);
			if (optional.isPresent()) {
				OtherDonationsItems otherDonationsItems = optional.get();
				otherDonationsItems.setOtherItem(dto.otherItem());
				otherDonationsItems.setQuantity(dto.quantity());
				otherDonationsItems.setUnit(dto.unit());
				otherDonationsItems.setPhoto(photoBytes);
				return optional;
			}

		} catch (IOException e) {
			e.printStackTrace();
		}
		return null;

	}

	public void deleteDetail(Integer donationsItemID) {
		otherDonationsItemsRepo.deleteById(donationsItemID);

	}

	public OtherDonationsItems updateByDonationsItems(OtherDonationsItems donationsItems) {
		return otherDonationsItemsRepo.save(donationsItems);
	}

}
