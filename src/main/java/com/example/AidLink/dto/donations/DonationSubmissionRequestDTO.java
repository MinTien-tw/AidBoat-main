package com.example.AidLink.dto.donations;

import java.util.List;
import java.util.UUID;

import com.example.AidLink.dto.otherDonations.OtherDonationsItemDetailDTO;

// 用來接批次提交用
public class DonationSubmissionRequestDTO{
		private UUID userId ;
		private Integer donationType ; 
		private List<OtherDonationsItemDetailDTO> items;
		
		public UUID getUserId() {
			return userId;
		}
		public void setUserId(UUID userId) {
			this.userId = userId;
		}
		public Integer getDonationType() {
			return donationType;
		}
		public void setDonationType(Integer donationType) {
			this.donationType = donationType;
		}
		public List<OtherDonationsItemDetailDTO> getItems() {
			return items;
		}
		public void setItems(List<OtherDonationsItemDetailDTO> items) {
			this.items = items;
		}

}
