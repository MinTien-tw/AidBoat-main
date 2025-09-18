package com.example.AidLink.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.AidLink.dto.distribution.DistributionItemsDTO;
import com.example.AidLink.entity.DistributionItems;
import com.example.AidLink.repository.DistributionItemsRepository;

import jakarta.transaction.Transactional;

@Service
public class DistributionItemsService {
	@Autowired
	private DistributionItemsRepository DistributionItemsRepo;

	@Transactional
	public DistributionItems addDistributionItem(DistributionItems distributionItems) {
		return DistributionItemsRepo.save(distributionItems);
	}
	
	@Transactional
	public DistributionItems updateDistributionItem(DistributionItems distributionItems) {
		return DistributionItemsRepo.save(distributionItems);
	}

	public List<DistributionItemsDTO> findByDemandsId(Integer demandsId, String type) {
		List<DistributionItems> distributionItems = DistributionItemsRepo.findByDemandsId(demandsId);
		List<DistributionItemsDTO> list = new ArrayList<>();
		if (type.equals("distirbution")) {
			for (DistributionItems distributionItem : distributionItems) {
				if (distributionItem.getDestination() != null) {
					DistributionItemsDTO distributionItemsDTO = new DistributionItemsDTO();
					distributionItemsDTO.setDistributionItemsId(distributionItem.getId());
					distributionItemsDTO.setItem(distributionItem.getInventory().getDemandItems().getItem().getName());
					distributionItemsDTO.setDestination(distributionItem.getDestination());
					distributionItemsDTO.setQuantity(distributionItem.getQuantity());
					list.add(distributionItemsDTO);
				}
			}
		}else {
			for (DistributionItems distributionItem : distributionItems) {
				if (distributionItem.getAccident() != null) {
					DistributionItemsDTO distributionItemsDTO = new DistributionItemsDTO();
					distributionItemsDTO.setDistributionItemsId(distributionItem.getId());
					distributionItemsDTO.setItem(distributionItem.getInventory().getDemandItems().getItem().getName());
					distributionItemsDTO.setAccident(distributionItem.getAccident());
					distributionItemsDTO.setQuantity(distributionItem.getQuantity());
					list.add(distributionItemsDTO);
				}
			}
		}
		return list;
	}
	
	public DistributionItems findById(Integer id) {
		Optional<DistributionItems> opt = DistributionItemsRepo.findById(id);
		DistributionItems distributionItem = opt.get();
		return distributionItem;
	}
	
	public void deleteById(Integer id) {
		DistributionItemsRepo.deleteById(id);
	}
}
