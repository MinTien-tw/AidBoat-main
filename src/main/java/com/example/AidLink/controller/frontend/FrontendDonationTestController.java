package com.example.AidLink.controller.frontend;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.json.JSONObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.AidLink.dto.distribution.DemandDonationsItemDTO;
import com.example.AidLink.dto.donationsItem.DemandForDonationResponse;
import com.example.AidLink.entity.DemandItems;
import com.example.AidLink.entity.Donations;
import com.example.AidLink.entity.DonationsItems;
import com.example.AidLink.entity.Users;
import com.example.AidLink.service.DemandService;
import com.example.AidLink.service.DonationsItemService;
import com.example.AidLink.service.DonationsService;
import com.example.AidLink.service.UsersService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/user/donation")
public class FrontendDonationTestController {
	@Autowired
	private DonationsService donationsService;

	@Autowired
	private DonationsItemService donationsItemService;

	@Autowired
	private UsersService usersService;

	@Autowired
	private DemandService demandService;

//	@PostMapping("/test/demandDonationPost1")
//	public String donationPost1(Integer type, String demandItem, Integer quantity,
//			@RequestParam("photo") MultipartFile photoFile, HttpSession httpSession) {
//		String account = (String) httpSession.getAttribute("loginAccount");
//
//		if (account == null || account.isEmpty()) {
//			return "redirect:/user/login"; // 假設你的登入頁是 /login
//		}
//
//		Users user = usersService.findUsersByAccount(account);
//		Donations donation = new Donations();
//		donation.setUser(user);
//		donation.setDonationType(type);
//		donationsService.addDonation(donation);
//
//		try {
//			DonationsItems donationItem = new DonationsItems();
//			donationItem.setDonations(donation);
//			donationItem.setDemandItem(demandItem);
//			donationItem.setQuantity(quantity);
//			donationItem.setPhoto(photoFile.isEmpty() ? null : photoFile.getBytes());
//			donationItem.setReviewStatus(0);
//			donationsItemService.addDonationItem(donationItem);
//		} catch (IOException e) {
//			e.printStackTrace();
//		}
//
//		return "frontend/users/test_demand_donation_ok";
//	}

	@GetMapping("")
	public DemandForDonationResponse demand() {
		return new DemandForDonationResponse(demandService.getDemandById(4));
	}

	@PostMapping(value = "/add", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public JSONObject donationPost(@RequestPart("json") DemandDonationsItemDTO donationsRequest,
			@RequestPart(value = "photo", required = false) MultipartFile photoFile, HttpServletRequest request)
			throws JsonMappingException, JsonProcessingException {

		JSONObject responseJson = new JSONObject();

		UUID id = UUID.fromString((String) request.getAttribute("id"));

		Optional<Users> users = usersService.findUserById(id);
		if (users.isEmpty()) {
			throw new RuntimeException("找不到用戶資訊");
		}
		Users user = users.get();
		Donations donation = new Donations();
		donation.setUser(user);
		donation.setDonationType(donationsRequest.getType());
		donationsService.addDonation(donation);

		try {
			List<DemandItems> demandItems = donationsItemService.findByDemandIdAndItemId(donationsRequest.getDemandId(),
					donationsRequest.getDemandItemId());
			for (DemandItems demandItem : demandItems) {
				DonationsItems donationItem = new DonationsItems();
				donationItem.setDonations(donation);
				donationItem.setDemandItem(demandItem);
				donationItem.setQuantity(donationsRequest.getQuantity());
				donationItem.setUnit(donationsRequest.getUnit());
				donationItem.setPhoto((photoFile != null && !photoFile.isEmpty()) ? photoFile.getBytes() : null);
				donationItem.setReviewStatus(0);
				donationsItemService.addDonationItem(donationItem);
			}
		} catch (IOException e) {
			responseJson.put("status", "error");
			responseJson.put("message", "Something wrong");
			return responseJson;
		}
		responseJson.put("status", "ok");
		return responseJson;
	}
}
