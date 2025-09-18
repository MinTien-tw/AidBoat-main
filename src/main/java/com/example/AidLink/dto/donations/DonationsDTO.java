package com.example.AidLink.dto.donations;

import java.util.Date;

import com.example.AidLink.entity.Users;
import com.fasterxml.jackson.annotation.JsonFormat;

public class DonationsDTO {
	private Integer id;
	private Users user;
	private Integer donationType;
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Taipei")
	private Date continentTime;
	private String aggregatedStatus;
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Taipei")
	private Date deteline;
	
	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public Users getUser() {
		return user;
	}
	public void setUser(Users user) {
		this.user = user;
	}
	public Integer getDonationType() {
		return donationType;
	}
	public void setDonationType(Integer donationType) {
		this.donationType = donationType;
	}
	public Date getContinentTime() {
		return continentTime;
	}
	public void setContinentTime(Date continentTime) {
		this.continentTime = continentTime;
	}
	public String getAggregatedStatus() {
		return aggregatedStatus;
	}
	public void setAggregatedStatus(String aggregatedStatus) {
		this.aggregatedStatus = aggregatedStatus;
	}
	public Date getDeteline() {
		return deteline;
	}
	public void setDeteline(Date deteline) {
		this.deteline = deteline;
	}
}
