package com.example.AidLink.dto.distribution;


public class WaitingDistributionDTO {
	private Integer id;
	private String demandName;
	private String distributionStatus;
	
	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	
	public String getDemandName() {
		return demandName;
	}
	public void setDemandName(String demandName) {
		this.demandName = demandName;
	}
	public String getDistributionStatus() {
		return distributionStatus;
	}
	public void setDistributionStatus(String distributionStatus) {
		this.distributionStatus = distributionStatus;
	}
	
	
}
