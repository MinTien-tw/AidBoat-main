package com.example.AidLink.dto.donationsItem;

import lombok.Data;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import com.example.AidLink.dto.demands.DemandResponse;

@Data
public class DemandForDonationResponse {
	// Demands 表的欄位
	private Integer id;
	private String title;
	private Boolean status;
	private Date start_date;
	private Date end_date;
	private String person;
	private String phone;
	private String email;
	private String address;
	private String image;
	private Date createdAt;
	private Date updatedAt;

	// 巢狀的 DemandItems 列表
	private List<DemandItemResponse> demandItems;

	@Data
	public static class DemandItemResponse {
		// 回應時，除了 ID，也一併帶上物資名稱
		private Integer itemId;
		private String itemName; // 物資名稱
		private Integer neededQuantity;
		private Integer receivedQuantity;
		private String unit;

		public DemandItemResponse(DemandResponse.DemandItemResponse sourceItem) {
			this.itemId = sourceItem.getItemId();
			this.itemName = sourceItem.getItemName();
			this.neededQuantity = sourceItem.getNeededQuantity();
			this.receivedQuantity = sourceItem.getReceivedQuantity();
			this.unit = sourceItem.getUnit();
		}
	}

	public DemandForDonationResponse(DemandResponse source) {
		this.id = source.getId();
		this.title = source.getTitle();
		this.status = source.getStatus();
		this.start_date = source.getStart_date();
		this.end_date = source.getEnd_date();
		this.person = source.getPerson();
		this.phone = source.getPhone();
		this.email = source.getEmail();
		this.address = source.getAddress();
		this.image = source.getImage();
		this.createdAt = source.getCreatedAt();
		this.updatedAt = source.getUpdatedAt();

		if (source.getDemandItems() != null) {
			this.demandItems = source.getDemandItems().stream() // 將來源 List 轉成 Stream
					.map(DemandForDonationResponse.DemandItemResponse::new) // 對每個元素呼叫轉換建構子
					.collect(Collectors.toList()); // 轉換後的新元素收集成一個新的 List
		}

	}

}