package com.example.AidLink.controller.admin;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.AidLink.dto.distribution.FindAllWaitReviewDTO;
import com.example.AidLink.dto.distribution.ReviewDTO;
import com.example.AidLink.entity.DemandItems;
import com.example.AidLink.entity.Demands;
import com.example.AidLink.entity.DonationsItems;
import com.example.AidLink.entity.Inventory;
import com.example.AidLink.entity.OtherDonationsItems;
import com.example.AidLink.entity.Users;
import com.example.AidLink.service.DonationsItemService;
import com.example.AidLink.service.InventoryService;
import com.example.AidLink.service.OtherDonationsItemsService;
import com.example.AidLink.service.UsersService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/charity/demandDonation")
public class AdminDonationTestController {

	@Autowired
	private DonationsItemService donationsItemService;

	@Autowired
	private OtherDonationsItemsService otherDonationsItemsService;

	@Autowired
	private UsersService userService;

	@Autowired
	private InventoryService inventoryService;

	private byte[] photo = null;

	@GetMapping("")
	public List<FindAllWaitReviewDTO> donation(@RequestParam(required = false) Integer reviewStatus,
			HttpServletRequest request) {
//		List<FindAllWaitReviewDTO> donationsItemsByReviewStatus = donationsItemService.findDonationsItemsByReviewStatus(0);
		UUID charityId = UUID.fromString((String) request.getAttribute("id"));

		return donationsItemService.findDonationsItemsByReviewStatus(reviewStatus, charityId);
	}

	// 查詢所有otherDonationsList
	@GetMapping("/otherdonation")
	public List<FindAllWaitReviewDTO> otherDonation(@RequestParam(required = false) Integer reviewStatus,
			HttpServletRequest request) {
		UUID charityId = UUID.fromString((String) request.getAttribute("id"));

		return otherDonationsItemsService.findOtherDonationsItemsByReviewStatus(reviewStatus);
	}

//	@GetMapping("/donationsItems/{donationsItemsId}")
//	public ResponseEntity<byte[]> getDonateImage(@PathVariable Integer donationsItemsId) {
//		Optional<DonationsItems> optionalEvent = donationsItemService.findById(donationsItemsId);
//		if (optionalEvent.isPresent()) {
//			byte[] imageData = optionalEvent.get().getPhoto();
//			if (imageData != null && imageData.length > 0) {
//				HttpHeaders headers = new HttpHeaders();
//				headers.setContentType(MediaType.IMAGE_JPEG);
//				return new ResponseEntity<>(imageData, headers, HttpStatus.OK);
//			}
//		}
//		return ResponseEntity.notFound().build();
//	}

	@PutMapping("/review")
	public JSONObject reviewDonation(@RequestBody ReviewDTO reviewDto) {
		JSONObject responseJson = new JSONObject();
		String type = reviewDto.getStatus();
		try {
			if (type.equals("募資")) {
				Optional<DonationsItems> optionalItem = donationsItemService.findById(reviewDto.getId());
				if (optionalItem.isPresent()) {
					DonationsItems donationsItem = optionalItem.get();

					if (reviewDto.getReviewStatus() == 1) {
						// 寫入累積數量
						DemandItems demandItem = donationsItem.getDemandItem();

						if (demandItem == null) {
							throw new IllegalStateException("DonationsItem  ID :" + donationsItem.getId()
									+ " is missing its associated DemandItem!");
						}

						int quantity = (donationsItem.getQuantity() != null) ? donationsItem.getQuantity() : 0;
						int oldReceivedQuantity = (demandItem.getReceivedQuantity() != null)
								? demandItem.getReceivedQuantity()
								: 0;
						int NeededQuantity = (demandItem.getNeededQuantity() != null) ? demandItem.getNeededQuantity()
								: 0;

						if ((quantity + oldReceivedQuantity) > NeededQuantity) {
							responseJson.put("status", "error");
							responseJson.put("message", "捐贈數量超過募資總數");
							return responseJson;
						}
						demandItem.setReceivedQuantity(quantity + oldReceivedQuantity);
						donationsItem.setReviewStatus(reviewDto.getReviewStatus());
						donationsItem.setReviewOpinion(reviewDto.getReviewOpinion());
						donationsItem.setReviewAt(new Date());
						donationsItemService.updateByDonationsItems(donationsItem);

						// 把物資丟到庫存
						List<Inventory> inventory = inventoryService.findByDemandItemsId(demandItem.getId());
						if (inventory.isEmpty()) {
							Inventory newItem = new Inventory();
							newItem.setDemandItems(demandItem);
							newItem.setStock(demandItem.getReceivedQuantity());
							inventoryService.addInventory(newItem);
						} else {
							Inventory item = inventory.get(0);
							item.setStock(demandItem.getReceivedQuantity());
							inventoryService.updateInventory(item);
						}
						// 判斷是否募資完畢
						if (demandItem.getNeededQuantity() == demandItem.getReceivedQuantity()) {
							Integer demandId = donationsItem.getDemandItem().getDemands().getId();
							List<DemandItems> demandItems = donationsItemService.findByDemandId(demandId);
							for (DemandItems item : demandItems) {
								if (item.getNeededQuantity() != item.getReceivedQuantity()) {
									responseJson.put("status", "ok");
									responseJson.put("message", "尚未募資完畢");
									return responseJson;
								}
							}
							Demands demand = demandItem.getDemands();
							demand.setDone(true);
							demand.setDistributionStatus("尚未分發");
							donationsItemService.updateByDonationsItems(donationsItem);
						}else {
							System.out.println("失敗");
						}
					} else {
						donationsItem.setReviewStatus(reviewDto.getReviewStatus());
						donationsItem.setReviewOpinion(reviewDto.getReviewOpinion());
						donationsItem.setReviewAt(new Date());
						donationsItemService.updateByDonationsItems(donationsItem);
					}
				} else {
					responseJson.put("status", "error");
					responseJson.put("message", "找不到資料");
					return responseJson;
				}
			} else {
				Optional<OtherDonationsItems> optionalItem = otherDonationsItemsService
						.findByDonationsItemID(reviewDto.getId());
				if (optionalItem.isPresent()) {
					OtherDonationsItems donationsItem = optionalItem.get();

					if (reviewDto.getReviewStatus() == 1) {
						donationsItem.setDistributeStatus("待分發");
					}
					donationsItem.setReviewStatus(reviewDto.getReviewStatus());
					donationsItem.setReviewOpinion(reviewDto.getReviewOpinion());
					donationsItem.setReviewAt(new Date());
					otherDonationsItemsService.updateByDonationsItems(donationsItem);
				} else {
					responseJson.put("status", "error");
					responseJson.put("message", "找不到資料");
					return responseJson;
				}
			}
		} catch (Exception e) {
			responseJson.put("status", "error");
			responseJson.put("message", "Something wrong: " + e.getMessage());
			return responseJson;
		}
		responseJson.put("status", "ok");
		return responseJson;
	}

	@GetMapping(path = "photo/{donationsItemsId}", produces = { MediaType.IMAGE_JPEG_VALUE })
	public @ResponseBody byte[] findPhotoById(@PathVariable Integer donationsItemsId) {
		byte[] result = null;
		Optional<DonationsItems> op = donationsItemService.findById(donationsItemsId);
		DonationsItems donationsItems = op.get();
		if (donationsItems != null) {
			result = donationsItems.getPhoto();
		}
		if (result == null || result.length == 0) {
			result = this.photo;
		}
		return result;
	}
}
