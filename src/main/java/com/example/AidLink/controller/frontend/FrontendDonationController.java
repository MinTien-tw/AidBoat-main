package com.example.AidLink.controller.frontend;



import java.util.Collections;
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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.AidLink.dto.demands.DemandResponse;
import com.example.AidLink.dto.donations.DonationsResponseDTO;
import com.example.AidLink.dto.donationsItem.DonationsDetailRequestDTO;
import com.example.AidLink.dto.donationsItem.DonationsItemDTO;
import com.example.AidLink.dto.donationsItem.DonationsItemDetailDTO;
import com.example.AidLink.dto.donationsItem.ResponseDTO;
import com.example.AidLink.dto.otherDonations.OtherDonationsItemDetailDTO;
import com.example.AidLink.dto.otherDonations.OtherDonationsResponseDTO;
import com.example.AidLink.entity.DonationsItems;
import com.example.AidLink.entity.Users;
import com.example.AidLink.service.DemandService;
import com.example.AidLink.service.DonationsItemService;
import com.example.AidLink.service.DonationsService;
import com.example.AidLink.service.TurnstileService;
import com.example.AidLink.service.UsersService;

import jakarta.servlet.http.HttpServletRequest;


@RestController
@RequestMapping("/user/donationNew")
public class FrontendDonationController {
	@Autowired
	private TurnstileService turnstileService;
	
	@Autowired
	private DonationsService donationsService;

	@Autowired
	private DonationsItemService donationsItemService;

	@Autowired
	private UsersService usersService;

	@Autowired
	private DemandService demandService;

	@GetMapping("/allDemand")
	public List<DemandResponse> allDemand() {
		return demandService.getAllDemand();
	}
	
	@GetMapping("")
	public DemandResponse demand() {
		return demandService.getDemandById(4);
	}
	
	@GetMapping("/findDemandById/{demandId}")
	public DemandResponse findDemandById(@PathVariable Integer demandId) {
		return demandService.getDemandById(demandId);
	}

	// 批次提交要相同的donationID(批次申請的改良版)
	@PostMapping("/submitDonation/{type}")
	public OtherDonationsResponseDTO submitFullDonation(@PathVariable Integer type,
			@RequestPart("json") DonationsDetailRequestDTO requestDTO,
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
			List<DonationsItemDetailDTO> detail = requestDTO.DonationsDetail();
			detail.size();
			if (detail != null && !detail.isEmpty()) {
				Integer donationHeaderId = donationsService.createDonationHeader(user, type);
				for (int i = 0; i < detail.size(); i++) {
					DonationsItemDetailDTO donationsItemDetailDTO = detail.get(i);
					MultipartFile photo = (photos != null && photos.size() > i) ? photos.get(i) : null; // 獲取對應的圖片
					
					donationsItemService.addDonationItemNew(donationHeaderId, donationsItemDetailDTO, photo);
				}
			}
			response.setSuccess(true);
			response.setMessage("捐贈提交成功，包含 " + detail.size() + " 筆明細");

		} catch (Exception e) {
			response.setSuccess(false);
			response.setMessage("提交過程中發生錯誤: " + e.getMessage());

		}
		return response;
	}
	
	// 查詢多筆donations
	@GetMapping("/findDonationsByUserAndType/{type}")
	public DonationsResponseDTO findDonationsByUserAndType(@PathVariable Integer type,HttpServletRequest request) {
		UUID id = UUID.fromString((String) request.getAttribute("id"));
		Optional<Users> users = usersService.findUserById(id);
		Users user = users.get();
		return donationsService.findDonations(user,type);
	}
	
	// 依照donationsId尋找Details
	@GetMapping("/findDonationsDetailsById/{donationsId}")
	public ResponseDTO findDonationsDetailsById(@PathVariable Integer donationsId) {
		List<DonationsItems> donationsDetail = donationsItemService.findDonationsDetail(donationsId);
			
		
		if (donationsDetail != null && !donationsDetail.isEmpty()) {
			List<DonationsItemDTO> collect = donationsDetail.stream()
					.map(entity -> new DonationsItemDTO(entity.getId(), entity.getDemandItem().getItem().getName(),
							entity.getQuantity(), entity.getUnit(), entity.getPhoto(),
							entity.getDonations().getContinentTime(),entity.getReviewOpinion(),entity.getReviewStatus()))
					.collect(Collectors.toList());
			DonationsItems donationsItems = donationsDetail.get(0);
			Integer id = donationsItems.getDemandItem().getDemands().getId();
			DemandResponse demandById = demandService.getDemandById(id);
			return new ResponseDTO(collect,demandById);
		} else {
			return new ResponseDTO(Collections.emptyList(),null);
		}
	}
	
	// 依照DonationsDetailId做data刪除
	@GetMapping("/deleteDonationsDetailById/{donationsItemId}")
	public String deleteDonationsDetailById(@PathVariable Integer donationsItemId) {
		JSONObject responseJson = new JSONObject();
		Optional<DonationsItems> item = donationsItemService.findById(donationsItemId);
		if (item.isPresent()) {
			Integer donationsId = item.get().getDonations().getId();
			donationsItemService.deleteDetail(donationsItemId);
			List<DonationsItems> DonationsDetail = donationsItemService
					.findDonationsDetail(donationsId);

			if (DonationsDetail.size() > 0) {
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
	
	
	@PostMapping("/updateDonationsDetailById/{donationsItemId}")
	public OtherDonationsResponseDTO updateDonationsDetailById(@PathVariable Integer donationsItemId, @RequestPart("dto") OtherDonationsItemDetailDTO dto,
			@RequestPart(value = "photo", required = false) MultipartFile photo) {
		OtherDonationsResponseDTO response = new OtherDonationsResponseDTO();
		Optional<DonationsItems> updateDetail = donationsItemService.updateDetail(donationsItemId, dto, photo);
		if (updateDetail != null) {
			response.setSuccess(true);
			response.setMessage("修改成功");
		} else {
			response.setSuccess(false);
			response.setMessage("修改失敗");
		}
		return response;
	}

	
}
