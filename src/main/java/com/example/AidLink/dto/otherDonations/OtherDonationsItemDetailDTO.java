package com.example.AidLink.dto.otherDonations;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URLConnection;
import java.util.Date;

public record OtherDonationsItemDetailDTO(
		Integer id, String otherItem, Integer quantity, String unit, byte[] photo,
		String photoType, Date continentTime, String reviewOpinion, Integer reviewStatus
// 先保留，這裡加上需要在對應的@Query 註解加上自訂的 JPQL

//		Integer reviewStatus,
//		String reviewOpinion
//		Date reviewDeadline,
//		Date reviewAt,
//		String distributeStatus,
//		String feedback,
//		byte[] feedbackPhoto
) {
	//  9 個參數正規建構子
	public OtherDonationsItemDetailDTO(
			Integer id, String otherItem, Integer quantity, String unit, byte[] photo, 																						// byte[]
			Date continentTime, String reviewOpinion, Integer reviewStatus) {
		// 先計算出 photoType
		this(id, otherItem, quantity, unit, photo, calculateMimeType(photo), //呼叫輔助方法來計算
				continentTime, reviewOpinion, reviewStatus);
	}
	/**
	 * 私有靜態輔助方法，專門用來計算 MIME 類型，讓建構子更乾淨。
	 * 
	 * @param photoBytes 圖片的 byte 陣列
	 * @return 圖片的 MIME 類型字串，或 null
	 */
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
