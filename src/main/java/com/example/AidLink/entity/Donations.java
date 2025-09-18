package com.example.AidLink.entity;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table
public class Donations {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	
	@JoinColumn(name = "fk_users_id", nullable = false)
	@ManyToOne(fetch = FetchType.LAZY)
	@JsonIgnore
	private Users user;
	
	private Integer donationType;
	
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@Temporal(TemporalType.TIMESTAMP)
	private Date continentTime;
	
	/* 一個紀錄有多個物品項目
	 * mappedBy = "order": 這段關係是由 OtherDonationsItems 類別中的 'donations' 屬性來維護的。
	 *  cascade = CascadeType.ALL: 告訴 JPA：「當我儲存、更新或刪除一個 Order 時，
	 *  自動對它關聯的所有 OtherDonationsItems 做同樣的操作。」
	 *  orphanRemoval = true: 當一個 OtherDonationsItems 從這個 List 中被移除時，也從資料庫刪除它。
	 * 
	 */
	@OneToMany(mappedBy = "donations",cascade = CascadeType.ALL,orphanRemoval = true)
	@JsonIgnore
	private List<OtherDonationsItems> otherItems = new ArrayList<>();
	
	@OneToMany(mappedBy = "donations", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<DonationsItems> donationsItems;
	
	@PrePersist
	public void onCreate() {
		if (continentTime == null) {
			continentTime = new Date();
		}
	}
	
	 // 方便操作的輔助方法
    public void addItem(OtherDonationsItems item) {
    		this.otherItems.add(item); 
    		
        item.setDonations(this); // 同時設定雙向關係
    }
	
	 
	

}
