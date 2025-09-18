package com.example.AidLink.dto.distribution;


public class DemandDonationsItemDTO {
	private Integer demandId;
	private Integer type;
	private Integer quantity;
	private String unit;
	private Integer demandItemId;

	public Integer getDemandId() {
		return demandId;
	}

	public void setDemandId(Integer demandId) {
		this.demandId = demandId;
	}

	public Integer getType() {
		return type;
	}

	public void setType(Integer type) {
		this.type = type;
	}

	public Integer getQuantity() {
		return quantity;
	}

	public void setQuantity(Integer quantity) {
		this.quantity = quantity;
	}

	public String getUnit() {
		return unit;
	}

	public void setUnit(String unit) {
		this.unit = unit;
	}

	public Integer getDemandItemId() {
		return demandItemId;
	}

	public void setDemandItemId(Integer demandItemId) {
		this.demandItemId = demandItemId;
	}


	
}
