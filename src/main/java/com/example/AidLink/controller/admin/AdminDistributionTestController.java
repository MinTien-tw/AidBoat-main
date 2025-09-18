package com.example.AidLink.controller.admin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.AidLink.dto.distribution.DistributionItemsDTO;
import com.example.AidLink.dto.distribution.WaitingDistributionDTO;
import com.example.AidLink.entity.Demands;
import com.example.AidLink.entity.DistributionItems;
import com.example.AidLink.entity.Inventory;
import com.example.AidLink.entity.Users;
import com.example.AidLink.service.DistributionItemsService;
import com.example.AidLink.service.DonationsItemService;
import com.example.AidLink.service.EmailService;
import com.example.AidLink.service.InventoryService;
import com.example.AidLink.service.UsersService;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;



@RestController
@RequestMapping("/charity/distribution")
public class AdminDistributionTestController {

	@Autowired
	private DonationsItemService donationsItemService;
	
	@Autowired
	private DistributionItemsService distributionItemsService;
	
	@Autowired
	private InventoryService inventoryService;
	
	@Autowired
	private UsersService usersService;
	
	@Autowired
	private EmailService emailService;

	@GetMapping("")
	public List<WaitingDistributionDTO> distribution(HttpServletRequest request) {
		UUID id= UUID.fromString((String)request.getAttribute("id"));
		
		return donationsItemService.findDonationWithDistribution(id);
	}
	
	@GetMapping("/list")
	public List<DistributionItemsDTO> distributionList(@RequestParam(required = false) Integer demandId) {
		return distributionItemsService.findByDemandsId(demandId,"distirbution");
	}
	
	@GetMapping("/accident/list")
	public List<DistributionItemsDTO> accidentList(@RequestParam(required = false) Integer demandId) {
		return distributionItemsService.findByDemandsId(demandId,"accident");
	}
	
	@GetMapping("/list/find")
	public DistributionItemsDTO findDistributionList(@RequestParam(required = false) Integer distributionItemsId) {
		DistributionItems distributionItem = distributionItemsService.findById(distributionItemsId);
		DistributionItemsDTO distributionItemsDTO = new DistributionItemsDTO();
		if(distributionItem.getDestination() != null) {
			distributionItemsDTO.setDestination(distributionItem.getDestination());
			distributionItemsDTO.setItem(distributionItem.getInventory().getDemandItems().getItem().getName());
			distributionItemsDTO.setInventoryId(distributionItem.getInventory().getId());
			distributionItemsDTO.setQuantity(distributionItem.getQuantity());
			distributionItemsDTO.setGetQuantity(distributionItem.getInventory().getDemandItems().getReceivedQuantity());
		}else {
			distributionItemsDTO.setAccident(distributionItem.getAccident());
			distributionItemsDTO.setItem(distributionItem.getInventory().getDemandItems().getItem().getName());
			distributionItemsDTO.setInventoryId(distributionItem.getInventory().getId());
			distributionItemsDTO.setQuantity(distributionItem.getQuantity());
			distributionItemsDTO.setGetQuantity(distributionItem.getInventory().getDemandItems().getReceivedQuantity());
		}
		return distributionItemsDTO;
	}
	
	@PutMapping("/accident")
	public JSONObject addAccident(@RequestPart("data") DistributionItemsDTO distributionItemsDTO) {
		JSONObject responseJson = new JSONObject();
		DistributionItems DistributionItems = new DistributionItems();
		Optional<Inventory> opt = inventoryService.findById(distributionItemsDTO.getInventoryId());
		Inventory inventory = opt.get();
		DistributionItems.setInventory(inventory);
		DistributionItems.setAccident(distributionItemsDTO.getAccident());
		DistributionItems.setQuantity(distributionItemsDTO.getQuantity());
		distributionItemsService.addDistributionItem(DistributionItems);
		inventory.setStock(inventory.getStock() - distributionItemsDTO.getQuantity());
		inventoryService.updateInventory(inventory);
		Demands demand = inventory.getDemandItems().getDemands();
		Integer demandId = demand.getId();
		if (inventory.getStock() == 0) {
			List<Inventory> Inventories = inventoryService.findByDemandId(demand.getId());
			boolean complete = true;
			for (Inventory thisInventory : Inventories) {
				if (thisInventory.getStock() != 0 ) {
					if (demand.getDistributionStatus().equals("尚未分發")) {
						demand.setDistributionStatus("分發中");
						inventoryService.updateInventory(inventory);
					}
					complete = false;
					break;
				}
			}
			if (complete == true) {
				demand.setDistributionStatus("分發完畢");
				inventoryService.updateInventory(inventory);
				List<UUID> usersId = donationsItemService.findDistinctUserIdsByDemandId(demandId);
				for(UUID userId : usersId) {
					Optional<Users> opt1 = usersService.findUserById(userId);
					Users user = opt1.get();
					String email = user.getUsersDetail().getEmail();
					emailService.sendComplete(email, demand.getTitle());
				}
			}
		} else {
			if (demand.getDistributionStatus().equals("尚未分發")) {
				demand.setDistributionStatus("分發中");
				inventoryService.updateInventory(inventory);
			}
		}
		return responseJson;
	}
	

//	@GetMapping("/feedback")
//	public List<WaitingDistributionDTO> feedback() {
//		return donationsItemService.findDonationWithFeedback();
//	}
	
//	@GetMapping("/noFeedback")
//	public List<WaitingDistributionDTO> noFeedback() {
//		return donationsItemService.findDonationWithNoFeedback();
//	}
	
	
}
