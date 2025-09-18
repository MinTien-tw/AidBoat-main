package com.example.AidLink.dto.items;

import java.util.List;

public class CategoryWithItems {
    private Integer id;
    private String name;
    private List<ItemResponse> items;
    
	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public List<ItemResponse> getItems() {
		return items;
	}
	public void setItems(List<ItemResponse> items) {
		this.items = items;
	}
}
