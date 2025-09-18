package com.example.AidLink.dto.coupon;

import java.util.List;

public class CouponResponseDTO {
	private	List<CouponCreateDTO> list;
	private	Boolean success;
	private	String message;
	
	public List<CouponCreateDTO> getList() {
		return list;
	}
	public void setList(List<CouponCreateDTO> list) {
		this.list = list;
	}
	public Boolean getSuccess() {
		return success;
	}
	public void setSuccess(Boolean success) {
		this.success = success;
	}
	public String getMessage() {
		return message;
	}
	public void setMessage(String message) {
		this.message = message;
	}
}
