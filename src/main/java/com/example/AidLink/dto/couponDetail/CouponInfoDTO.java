package com.example.AidLink.dto.couponDetail;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URLConnection;
import java.util.Date;

public record CouponInfoDTO(
		Integer levelId, // 等級
		String name, 
		String content, 
		String location,
		String notes,
		byte[] photo,
		String photoType, 
		Date createdAt,
		Date expiryAt) {

	public CouponInfoDTO(Integer levelId, String name, String content, String location,String notes, byte[] photo, Date createdAt,Date expiryAt) {
		this(levelId, name, content, location, notes, photo, calculateMimeType(photo), createdAt, expiryAt);
	}

	private static String calculateMimeType(byte[] photoBytes) {
		if (photoBytes == null || photoBytes.length == 0) {
			return null;
		}
		try {
			return URLConnection.guessContentTypeFromStream(new ByteArrayInputStream(photoBytes));
		} catch (IOException e) {
			e.printStackTrace();
			return null;
		}
	}

}
