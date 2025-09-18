package com.example.AidLink.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table
public class Level {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	private Integer lv;
	
	// 等級名稱
	@Column(length = 30)
	private String name;
	
	// 達成此等級所需的最低成功捐贈次數
	private Integer reviewCount;
	
	@Column(length = 100)
	private String content;
	
	// 等級的成就圖示 (以二進位資料儲存)
	@Lob
	private byte[] icon;

}
