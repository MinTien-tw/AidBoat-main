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
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table
public class DonationsItems {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@JoinColumn(name = "fk_donations_id",nullable = false)
	@ManyToOne(fetch = FetchType.LAZY)
	private Donations donations;
	
//	@JoinColumn(name = "demands_id",nullable = false)
//	@ManyToOne(fetch = FetchType.LAZY)
//	private Demands demands;
	
	@JoinColumn(name = "fk_demand_item_id",nullable = false)
	@ManyToOne(fetch = FetchType.LAZY)
	private DemandItems demandItem;
	
	private Integer quantity;
	
	private String unit;
	
	@Lob
	private byte[] photo;
	
	private Integer reviewStatus;
	
	private String reviewOpinion;
	
	private Date reviewDeadline;
	
	private Date reviewAt;
	
	private String distributionStatus;
	
	private String distributionAccident;
	
	@Column(name = "feedback", columnDefinition = "nvarchar(500)")
	private String feedback;
	
	@Lob
	private byte[] feedbackPhoto;
}
