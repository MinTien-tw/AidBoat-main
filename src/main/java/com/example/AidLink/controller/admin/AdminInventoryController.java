package com.example.AidLink.controller.admin;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.AidLink.dto.distribution.DistributionItemsDTO;
import com.example.AidLink.dto.distribution.InventoryDTO;
import com.example.AidLink.entity.Demands;
import com.example.AidLink.entity.DistributionItems;
import com.example.AidLink.entity.Inventory;
import com.example.AidLink.entity.Users;
import com.example.AidLink.service.DistributionItemsService;
import com.example.AidLink.service.DonationsItemService;
import com.example.AidLink.service.EmailService;
import com.example.AidLink.service.InventoryService;
import com.example.AidLink.service.UsersService;

import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;

@RestController
@RequestMapping("/charity/inventory")
public class AdminInventoryController {

	@Autowired
	private InventoryService inventoryService;

	@Autowired
	private DistributionItemsService distributionItemsService;

	@Autowired
	private DonationsItemService donationsItemService;

	@Autowired
	private UsersService usersService;

	@Autowired
	private EmailService emailService;

	@GetMapping("")
	public List<InventoryDTO> getInventoryByDemand(@RequestParam(required = false) Integer demandId) {
		List<InventoryDTO> list = new ArrayList<>();
		List<Inventory> Inventories = inventoryService.findByDemandId(demandId);
		for (Inventory inventory : Inventories) {
			InventoryDTO newInventory = new InventoryDTO();
			newInventory.setId(inventory.getId());
			newInventory.setStock(inventory.getStock());
			newInventory.setItemName(inventory.getDemandItems().getItem().getName());
			list.add(newInventory);
		}
		return list;
	}

	@PutMapping("/distribution")
	public JSONObject updateInventory(@RequestPart("data") DistributionItemsDTO distributionItemsDTO) {
		JSONObject responseJson = new JSONObject();
		DistributionItems distributionItem = new DistributionItems();
		Optional<Inventory> opt = inventoryService.findById(distributionItemsDTO.getInventoryId());
		Inventory inventory = opt.get();
		distributionItem.setInventory(inventory);
		distributionItem.setDestination(distributionItemsDTO.getDestination());
		distributionItem.setQuantity(distributionItemsDTO.getQuantity());
		distributionItemsService.addDistributionItem(distributionItem);
		inventory.setStock(inventory.getStock() - distributionItemsDTO.getQuantity());
		inventoryService.updateInventory(inventory);
		Demands demand = inventory.getDemandItems().getDemands();
		Integer demandId = demand.getId();
		if (inventory.getStock() == 0) {
			List<Inventory> Inventories = inventoryService.findByDemandId(demand.getId());
			boolean complete = true;
			for (Inventory thisInventory : Inventories) {
				if (thisInventory.getStock() != 0) {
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
				for (UUID userId : usersId) {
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

	@PutMapping("/distribution/edit")
	public JSONObject editInventory(@RequestPart("data") DistributionItemsDTO distributionItemsDTO) {
		JSONObject responseJson = new JSONObject();
		DistributionItems distributionItem = distributionItemsService
				.findById(distributionItemsDTO.getDistributionItemsId());
		Optional<Inventory> opt = inventoryService.findById(distributionItemsDTO.getInventoryId());
		Inventory inventory = opt.get();
		distributionItem.setInventory(inventory);
		if (distributionItemsDTO.getDestination() != null && !distributionItemsDTO.getDestination().isEmpty()) {
			distributionItem.setDestination(distributionItemsDTO.getDestination());
		} else {
			distributionItem.setAccident(distributionItemsDTO.getAccident());
		}
		distributionItem.setQuantity(distributionItemsDTO.getQuantity());
		distributionItemsService.updateDistributionItem(distributionItem);
		inventory.setStock(
				inventory.getStock() + distributionItemsDTO.getOldQuantity() - distributionItemsDTO.getQuantity());
		inventoryService.updateInventory(inventory);
		Demands demand = inventory.getDemandItems().getDemands();
		Integer demandId = demand.getId();
		if (inventory.getStock() <= 0) {
			List<Inventory> Inventories = inventoryService.findByDemandId(demand.getId());
			boolean complete = true;
			for (Inventory thisInventory : Inventories) {
				if (thisInventory.getStock() > 0) {
					if (demand.getDistributionStatus().equals("尚未分發")
							|| demand.getDistributionStatus().equals("分發完畢")) {
						demand.setDistributionStatus("分發中");
						inventoryService.updateInventory(inventory);
					}
					complete = false;
					break;
				}
			}
			if (complete == true && !demand.getDistributionStatus().equals("分發完畢")) {
				demand.setDistributionStatus("分發完畢");
				inventoryService.updateInventory(inventory);
				List<UUID> usersId = donationsItemService.findDistinctUserIdsByDemandId(demandId);
				for (UUID userId : usersId) {
					Optional<Users> opt1 = usersService.findUserById(userId);
					Users user = opt1.get();
					String email = user.getUsersDetail().getEmail();
					emailService.sendComplete(email, demand.getTitle());
				}
			}
		} else {
			if (demand.getDistributionStatus().equals("尚未分發") || demand.getDistributionStatus().equals("分發完畢")) {
				demand.setDistributionStatus("分發中");
				inventoryService.updateInventory(inventory);
			}
		}
		return responseJson;
	}

	@DeleteMapping("/distribution/delete")
	public JSONObject deleteInventory(@RequestParam(required = false) Integer distributionItemsId) {
		JSONObject responseJson = new JSONObject();
		DistributionItems distributionItem = distributionItemsService.findById(distributionItemsId);
		Optional<Inventory> opt = inventoryService.findById(distributionItem.getInventory().getId());
		Inventory inventory = opt.get();
		inventory.setStock(inventory.getStock() + distributionItem.getQuantity());
		inventoryService.updateInventory(inventory);
		distributionItemsService.deleteById(distributionItemsId);
		Demands demand = inventory.getDemandItems().getDemands();
		Integer demandId = demand.getId();
		if (inventory.getStock() <= 0) {
			List<Inventory> Inventories = inventoryService.findByDemandId(demand.getId());
			boolean complete = true;
			for (Inventory thisInventory : Inventories) {
				if (thisInventory.getStock() > 0) {
					if (demand.getDistributionStatus().equals("尚未分發")
							|| demand.getDistributionStatus().equals("分發完畢")) {
						demand.setDistributionStatus("分發中");
						inventoryService.updateInventory(inventory);
					}
					complete = false;
					break;
				}
			}
			if (complete == true && !demand.getDistributionStatus().equals("分發完畢")) {
				demand.setDistributionStatus("分發完畢");
				inventoryService.updateInventory(inventory);
				List<UUID> usersId = donationsItemService.findDistinctUserIdsByDemandId(demandId);
				for (UUID userId : usersId) {
					Optional<Users> opt1 = usersService.findUserById(userId);
					Users user = opt1.get();
					String email = user.getUsersDetail().getEmail();
					emailService.sendComplete(email, demand.getTitle());
				}
			}
		} else {
			if (demand.getDistributionStatus().equals("尚未分發") || demand.getDistributionStatus().equals("分發完畢")) {
				demand.setDistributionStatus("分發中");
				inventoryService.updateInventory(inventory);
			}
		}
		return responseJson;
	}

}
