package com.example.AidLink.dto.user;

import java.util.Date;

public record ProfileResponse(String account,
	    Date createdAt,     
	    String fullname,
	    String email,
	    String phone,
	    byte[] picture,
	    String address) {

}
