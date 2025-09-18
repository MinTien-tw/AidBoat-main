package com.example.AidLink.dto.distribution;

public class DistributionItemsDTO {
	private Integer inventoryId;
	private Integer distributionItemsId;
	private String item;
	private Integer oldQuantity;
	private Integer quantity;
	private String destination;
	private String accident;
	private Integer getQuantity;
	
	public Integer getInventoryId() {
		return inventoryId;
	}
	public void setInventoryId(Integer inventoryId) {
		this.inventoryId = inventoryId;
	}
	public Integer getQuantity() {
		return quantity;
	}
	public void setQuantity(Integer quantity) {
		this.quantity = quantity;
	}
	public String getDestination() {
		return destination;
	}
	public void setDestination(String destination) {
		this.destination = destination;
	}
	public String getItem() {
		return item;
	}
	public void setItem(String item) {
		this.item = item;
	}
	public String getAccident() {
		return accident;
	}
	public void setAccident(String accident) {
		this.accident = accident;
	}
	public Integer getDistributionItemsId() {
		return distributionItemsId;
	}
	public void setDistributionItemsId(Integer distributionItemsId) {
		this.distributionItemsId = distributionItemsId;
	}
	public Integer getOldQuantity() {
		return oldQuantity;
	}
	public void setOldQuantity(Integer oldQuantity) {
		this.oldQuantity = oldQuantity;
	}
	public Integer getGetQuantity() {
		return getQuantity;
	}
	public void setGetQuantity(Integer getQuantity) {
		this.getQuantity = getQuantity;
	}
}
