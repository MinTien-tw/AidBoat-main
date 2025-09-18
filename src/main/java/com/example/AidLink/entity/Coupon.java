package com.example.AidLink.entity;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@Entity
@Table
public class Coupon {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "level_id", nullable = false)
	private Level level;
	
	@Column(length = 30)
	private String name;
	
	@Column(length = 100)
	private String content;
	
	/* 優惠券是否啟用
	 * 0 為未啟用
	 * 1 為以啟用
	 * 2 為已過期
	 */
	private Integer type;
	
	// 使用地點
	private String location;
	
	// 注意事項
	private String notes;
	@Lob
	private byte[] photo;
	
	private Date createdAt;
	
	private Date expiryAt;
	
}
