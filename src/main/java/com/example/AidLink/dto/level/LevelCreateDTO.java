package com.example.AidLink.dto.level;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URLConnection;

public record LevelCreateDTO(
		Integer lv,
	    String name,
	    String content,
	    Integer reviewCount,
	    byte[] icon,
	    String iconType) {
	public LevelCreateDTO(Integer lv,
		    String name,
		    String content,
		    Integer reviewCount,
		    byte[] icon) {
		this(lv, name, content, reviewCount, icon, calculateMimeType(icon));
	}
	
	private static String calculateMimeType(byte[] icon) {
		if (icon == null || icon.length == 0) {
			return null;
		}
		try {
			return URLConnection.guessContentTypeFromStream(new ByteArrayInputStream(icon));
		} catch (IOException e) {
			e.printStackTrace();
			return null;
		}
	}
}