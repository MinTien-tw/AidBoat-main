package com.example.AidLink.dto.coupon;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URLConnection;
import java.util.Date;

public record CouponCreateDTO(
		Integer couponId, 
		String name, 
		String content, 
		Integer type, 
		Integer lv,
		String location,
		String notes,
		byte[] photo,
		String photoType, 
		Date createdAt,
		Date expiryAt) {

	public CouponCreateDTO(Integer levelId, String name, String content, Integer type,Integer lv,String location,String notes, byte[] photo, Date createdAt,Date expiryAt) {
		this(levelId, name, content, type, lv, location, notes, photo, calculateMimeType(photo), createdAt, expiryAt);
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
