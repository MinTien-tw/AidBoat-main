package com.example.AidLink.entity;

import java.util.Date;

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
public class OtherDonationsItems {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@ManyToOne (fetch = FetchType.LAZY,optional = false)
	@JoinColumn(name = "fk_donations_id")
	private Donations donations;
	
	@JoinColumn(name = "fk_users_id", nullable = false)
	@ManyToOne(fetch = FetchType.LAZY)
	private Users user;
	
	private Integer quantity;
	
	private String unit;
	
	@Lob
	private byte[] photo;
	
	private String otherItem;
	
	private Integer reviewStatus;
	
	private String reviewOpinion;
	
	private Date reviewDeadline;
	
	private Date reviewAt;
	
	private String distributeStatus;
	
	private String feedback;
	
	@Lob
	private byte[] feedbackPhoto;
	

}
