package com.example.AidLink.dto.otherDonations;

import java.util.List;

import com.example.AidLink.entity.OtherDonationsItems;

public class OtherDonationsResponseDTO {
	private List<OtherDonationsItems> list;
	private Boolean success;
    private String message;
    
	public List<OtherDonationsItems> getList() {
		return list;
	}
	public void setList(List<OtherDonationsItems> list) {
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
