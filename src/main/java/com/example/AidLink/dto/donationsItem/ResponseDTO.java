package com.example.AidLink.dto.donationsItem;

import java.util.List;

import com.example.AidLink.dto.demands.DemandResponse;

public record ResponseDTO(List<DonationsItemDTO> list,
		DemandResponse demandResponse) {
	
}
