package com.example.AidLink.controller.frontend;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;

import com.example.AidLink.dto.donations.DonationsResponseDTO;
import com.example.AidLink.dto.otherDonations.OtherDonationsItemDetailDTO;
import com.example.AidLink.dto.otherDonations.OtherDonationsItemDetailWithAccountDTO;
import com.example.AidLink.dto.otherDonations.ResponseDTO;
import com.example.AidLink.dto.otherDonations.UserRoleResponseDTO;
import com.example.AidLink.dto.otherDonations.OtherDonationsResponseDTO;
import com.example.AidLink.entity.OtherDonationsItems;
import com.example.AidLink.entity.Users;
import com.example.AidLink.entity.UsersDetail;
import com.example.AidLink.service.*;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/user/otherDonations")
public class FrontendOtherDonationsItemsController {
	@Autowired
	private TurnstileService turnstileService;
	
	@Autowired
	private DonationsService donationsService;

	@Autowired
	private OtherDonationsItemsService otherDonationsItemsService;

	@Autowired
	private UsersService usersService;
	
	@GetMapping("/findAllCharity")
	public List<UserRoleResponseDTO> findAllCharity() {
		
		List<Users> usersByRole = usersService.findUsersByRole("CHARITY");
		 return usersByRole.stream()
		            .map(this::convertUserToDetailDTO) // 呼叫更新後的轉換方法
		            .collect(Collectors.toList());

	}
	// 要寫到service 先寫這
	private UserRoleResponseDTO convertUserToDetailDTO(Users user) {
		UsersDetail detail = user.getUsersDetail();
		
		String Account = (detail != null) ? user.getAccount() : null;
		Date CreatedAt = (detail != null) ? user.getCreatedAt() : null;
		String fullname = (detail != null) ? detail.getFullname() : null;
		String email = (detail != null) ? detail.getEmail() : null;
		String phone = (detail != null) ? detail.getPhone() : null;
		byte[] picture = (detail != null) ? detail.getPicture() : null;
		String address = (detail != null) ? detail.getAddress() : null; 
		
		return new UserRoleResponseDTO(
				Account,
				CreatedAt, 
				fullname,
				email,
				phone,
				picture,
				address 
				);
	}
	

	

	// 查詢多筆donations
	@GetMapping("/findDonationsByUserAndType/{type}")
	public DonationsResponseDTO findDonationsByUserAndType(@PathVariable Integer type,HttpServletRequest request) {
		UUID id = UUID.fromString((String) request.getAttribute("id"));
		Optional<Users> users = usersService.findUserById(id);
		Users user = users.get();
		return donationsService.findOtherDonations(user,type);
	}


	// 依照donationsId尋找Details
	@GetMapping("/findOtherDonationsDetailsById/{donationsId}")
	public ResponseDTO findOtherDonationsDetailsById(@PathVariable Integer donationsId) {
		List<OtherDonationsItems> otherDonationsDetail = otherDonationsItemsService.findOtherDonationsDetails(donationsId);
		OtherDonationsItems otherDonationsItems = otherDonationsDetail.get(0);
		UUID id = otherDonationsItems.getUser().getId();
		UsersDetail usersDetail = usersService.findUsersDetailById(id)
											  .orElseThrow(()->
											  		new EntityNotFoundException("捐贈對象資料"));
		UserRoleResponseDTO userRoleResponseDTO = new UserRoleResponseDTO(usersDetail.getUsers().getAccount(),
								usersDetail.getCreatedAt(),
								usersDetail.getFullname(),
								usersDetail.getEmail(),
								usersDetail.getPhone(),
								usersDetail.getPicture(),
								usersDetail.getAddress());
		if (otherDonationsDetail != null && !otherDonationsDetail.isEmpty()) {
			List<OtherDonationsItemDetailDTO> collect = otherDonationsDetail.stream()
					.map(entity -> new OtherDonationsItemDetailDTO(entity.getId(), entity.getOtherItem(),
							entity.getQuantity(), entity.getUnit(), entity.getPhoto(),
							entity.getDonations().getContinentTime(),entity.getReviewOpinion(),entity.getReviewStatus()))
					.collect(Collectors.toList());
			return new ResponseDTO(collect,userRoleResponseDTO);
		} else {
			return new ResponseDTO(Collections.emptyList(),null);
		}
	}


	// 批次提交要相同的donationID(批次申請的改良版)
	@PostMapping("/submitDonation/{type}")
	public OtherDonationsResponseDTO submitFullDonation(@PathVariable Integer type,
			@RequestPart("json") OtherDonationsItemDetailWithAccountDTO requestDTO,
			@RequestPart(value = "photos", required = false) List<MultipartFile> photos,HttpServletRequest request) {
		boolean isHuman = turnstileService.verify(requestDTO.turnstileToken());
		OtherDonationsResponseDTO response = new OtherDonationsResponseDTO();
		// 驗證失敗，回傳錯誤並中斷請求
        if (!isHuman) {
            // 使用 Map 來回傳一個 JSON 格式的錯誤訊息
        	response.setSuccess(false);
        	response.setMessage("機器人驗證失敗，請求被拒絕。");
            return response;
        }
		
		try {
			UUID id = UUID.fromString((String) request.getAttribute("id"));
			Optional<Users> users = usersService.findUserById(id);
			Users user = users.get();
			String account = requestDTO.charityAccount();
			Users userByCharity = usersService.findUsersByAccount(account);
			
			if (requestDTO != null && !requestDTO.DonationsItemDetail().isEmpty()) {
				Integer donationHeaderId = donationsService.createDonationHeader(user, type);
				for (int i = 0; i < requestDTO.DonationsItemDetail().size(); i++) {
					OtherDonationsItemDetailDTO itemDTO = requestDTO.DonationsItemDetail().get(i);
					MultipartFile photo = (photos != null && photos.size() > i) ? photos.get(i) : null; // 獲取對應的圖片
					
					donationsService.addOtherDonationItem(donationHeaderId,userByCharity, itemDTO, photo);
				}
			}
			response.setSuccess(true);
			response.setMessage("捐贈提交成功，包含 " + requestDTO.DonationsItemDetail().size() + " 筆明細");

		} catch (Exception e) {
			response.setSuccess(false);
			response.setMessage("提交過程中發生錯誤: " + e.getMessage());

		}
		return response;
	}

	// ===================== 暫存，要改成批次新增。=================
	// // 新增自主捐贈
	// /* 前端要送檔案跟JSON進來
	// * @RequestPart("json") 用來接收json
	// * @RequestPart("photo") 用來接收檔案
	// */
	// @PostMapping("/otherDonationPost/{type}")
	// public ResponseDetailDTO otherDonationsPost(@PathVariable Integer type,
	// @RequestPart("json") String json) {
	// ResponseDetailDTO response = new ResponseDetailDTO();

	// JSONObject jsonObj = new JSONObject(json);

	// String otherItem = jsonObj.isNull("otherItem") ? null :
	// jsonObj.getString("otherItem");
	// // String photo= jsonObj.isNull("photo") ? null :jsonObj.getString("photo");
	// // byte[] photo = null;
	// // photo = Base64.getDecoder().decode(base64Photo);
	// Integer quantity = jsonObj.isNull("quantity") ? null :
	// jsonObj.getInt("quantity");
	// String unit = jsonObj.isNull("unit") ? null : jsonObj.getString("unit");
	// if (otherItem == null) {
	// response.setSuccess(false);
	// response.setMessage("otherItem是必要欄位");
	// } else if (quantity == null) {
	// response.setSuccess(false);
	// response.setMessage("quantity是必要欄位");
	// } else if (unit == null) {
	// response.setSuccess(false);
	// response.setMessage("unit是必要欄位");
	// } else {
	// Users user = usersService.findUsersByAccount("user1");
	// donationsService.addOtherDonation(otherItem, unit, quantity, user, type);
	// response.setSuccess(true);
	// response.setMessage("新增成功");
	// }
	// return response;
	// }

	// 依照otherDonationsId做data修改 --正常
//	@PostMapping("/updateOtherDonationsById/{donationsItemId}")
//	public OtherDonationsResponseDTO updateOtherDonationsById(@PathVariable Integer donationsItemId, @RequestPart("json") String json,
//			@RequestPart(value = "photo", required = false) MultipartFile photo) {
//		OtherDonationsResponseDTO response = new OtherDonationsResponseDTO();
//		Optional<OtherDonationsItems> updateDetail = otherDonationsItemsService.updateDetail(donationsItemId, json,photo);
//		if (updateDetail != null) {
//			response.setSuccess(true);
//			response.setMessage("修改成功");
//		} else {
//			response.setSuccess(false);
//			response.setMessage("修改失敗");
//		}
//		return response;
//	}
	
	@PostMapping("/updateOtherDonationsById/{donationsItemId}")
	public OtherDonationsResponseDTO updateOtherDonationsById(@PathVariable Integer donationsItemId, @RequestPart("dto") OtherDonationsItemDetailDTO dto,
			@RequestPart(value = "photo", required = false) MultipartFile photo) {
		OtherDonationsResponseDTO response = new OtherDonationsResponseDTO();
		Optional<OtherDonationsItems> updateDetail = otherDonationsItemsService.updateDetail(donationsItemId, dto,photo);
		if (updateDetail != null) {
			response.setSuccess(true);
			response.setMessage("修改成功");
		} else {
			response.setSuccess(false);
			response.setMessage("修改失敗");
		}
		return response;
	}

	// 依照otherDonationsId做data刪除
	@GetMapping("/deleteOtherDonationsById/{donationsItemId}")
	public String deleteOtherDonationsById(@PathVariable Integer donationsItemId) {
		JSONObject responseJson = new JSONObject();

		Optional<OtherDonationsItems> item = otherDonationsItemsService.findByDonationsItemID(donationsItemId);
		if (item.isPresent()) {
			Integer donationsId = item.get().getDonations().getId();

			otherDonationsItemsService.deleteDetail(donationsItemId);
			List<OtherDonationsItems> otherDonationsDetails = otherDonationsItemsService
					.findOtherDonationsDetails(donationsId);

			if (otherDonationsDetails.size() > 0) {
				responseJson.put("success", true);
				responseJson.put("message", "刪除成功");
				return responseJson.toString();
			} else {
				// Integer donationType = donations.getDonationType();
				donationsService.deleteDonations(donationsId);
				responseJson.put("success", true );
				responseJson.put("message", "刪除成功，請重新選擇團體申請!");
				return responseJson.toString();
			}
		}
		return null;
	}

	// ==================================

	// 聯表查詢會用在上面的findDonationsByUserAndType
	// @GetMapping("/test/otherDonationFindByTypeGet")
	// public String findOtherDonationsget(HttpSession httpSession,Integer
	// type,Model model) {
	// String account =(String) httpSession.getAttribute("loginAccount");
	// List<OtherDonationsItemDetailDTO> donations =
	// donationsService.findOtherDonations(account, type);
	// model.addAttribute("Donations",donations);
	// return "frontend/donations/test_find_other_donation_OK";
	// }

}
