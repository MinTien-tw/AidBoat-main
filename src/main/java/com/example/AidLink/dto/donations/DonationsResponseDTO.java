package com.example.AidLink.dto.donations;

import java.util.List;

public class DonationsResponseDTO {
	private List<DonationsDTO> list;
	
	private Integer totalCount;

	public List<DonationsDTO> getList() {
		return list;
	}

	public void setList(List<DonationsDTO> list) {
		this.list = list;
	}

	public Integer getTotalCount() {
		return totalCount;
	}

	public void setTotalCount(Integer totalCount) {
		this.totalCount = totalCount;
	}

}
