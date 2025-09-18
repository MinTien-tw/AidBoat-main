package com.example.AidLink.dto.otherDonations;

import java.util.Date;

public record UserRoleResponseDTO(String account,
	    Date createdAt,     
	    String fullname,
	    String email,
	    String phone,
	    byte[] picture,
	    String address
	    ) {

}
