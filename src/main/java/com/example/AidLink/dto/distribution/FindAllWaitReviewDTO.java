package com.example.AidLink.dto.distribution;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URLConnection;


import lombok.Data;

@Data
public class FindAllWaitReviewDTO {
	private Integer id;
	private String userAccount;
	private Integer quantity;
	private String unit;
	private byte[] photo;
	private String photoType;
	private String demandItem;
	private String review;
	private String opinion;
	private String demandName;
	private String charityName;

	public void setPhoto(byte[] photo) {
		this.photo = photo;
		try {
			String mimeType = URLConnection.guessContentTypeFromStream(new ByteArrayInputStream(photo));
			this.photoType = mimeType;
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
}
