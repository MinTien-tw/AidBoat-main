package com.example.AidLink.dto.otherDonations;

import java.util.List;


public record ResponseDTO(List<OtherDonationsItemDetailDTO> list,
		UserRoleResponseDTO userRoleResponseDTO) {
	
}
