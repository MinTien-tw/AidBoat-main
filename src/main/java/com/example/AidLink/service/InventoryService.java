package com.example.AidLink.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.AidLink.entity.Inventory;
import com.example.AidLink.repository.InventoryRepository;

import jakarta.transaction.Transactional;

@Service
public class InventoryService {
	@Autowired
	private InventoryRepository inventoryRepo;

	@Transactional
	public Inventory addInventory(Inventory inventory) {
		return inventoryRepo.save(inventory);
	}

	public List<Inventory> findByDemandItemsId(Integer demandItemsId) {
		return inventoryRepo.findByDemandItemsId(demandItemsId);
	}

	@Transactional
	public Inventory updateInventory(Inventory inventory) {
		return inventoryRepo.save(inventory);
	}

	public List<Inventory> findByDemandId(Integer demandId) {
		return inventoryRepo.findByDemandsId(demandId);
	}

	public Optional<Inventory> findById(Integer id) {
		return inventoryRepo.findById(id);
	}
	
}
