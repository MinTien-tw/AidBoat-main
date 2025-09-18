package com.example.AidLink.entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "Event")
public class Event {

	// 活動ID
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer eventId;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id")
	@JsonIgnore
	private Users users;

	// 活動標題
	@Column(name = "event_title", length = 255, nullable = false, columnDefinition = "NVARCHAR(255)")
	private String eventTitle;

	// 活動描述
	@Column(name = "event_description", columnDefinition = "nvarchar(max)")
	private String eventDescription;

	// 活動地點
	@Column(name = "event_location", columnDefinition = "nvarchar(max)")
	private String eventLocation;

	// 活動開始時間
	@Column(name = "event_start_date", nullable = false)
	@DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
	private LocalDateTime eventStartDate;

	// 活動結束時間
	@Column(name = "event_end_date", nullable = false)
	@DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
	private LocalDateTime eventEndDate;

	// 活動報名時間
	@Column(name = "event_registration_start", nullable = false)
	@DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
	private LocalDateTime eventRegistrationStartAt;

	// 活動報名截止時間
	@Column(name = "event_registration_end", nullable = false)
	@DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
	private LocalDateTime eventRegistrationEndAt;

	// 活動人數上限
	@Column(name = "event_capacity")
	private Integer eventCapacity;

	// 活動狀態 0:草稿 1:公開 2:取消
	@Column(name = "event_status")
	private Integer eventStatus = 0;

	// 活動建立時間
	@Column(name = "event_created_at", nullable = false)
	@DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
	private LocalDateTime eventCreatedAt = LocalDateTime.now(); // 新增活動建立時間

	// 活動更新時間
	@Column(name = "event_updated_at")
	@DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
	private LocalDateTime eventUpdatedAt = LocalDateTime.now();

	@Column(name = "allow_waitlist")
	private Boolean allowWaitlist = true;

	@Column(name = "waitlist_capacity")
	private Integer waitlistCapacity;

	@Lob
	private byte[] eventImage;

	@Column(name = "event_image_type", length = 255)
	private String eventImageType;

	@Transient
	private String userFullName;

	@Transient
	private boolean joined;

	@Transient
	private int participantCount;

	@Transient
	public String getFormattedEventDate() {
		if (eventStartDate != null) {
			return eventStartDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
		}
		return "未設定";
	}

	@Transient
	public String getFormattedEventEndDate() {
		if (eventEndDate != null) {
			return eventEndDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
		}
		return "未設定";
	}

	@Transient
	public boolean isRegistrationOpen() {
		LocalDateTime now = LocalDateTime.now();
		boolean afterStart = (eventRegistrationStartAt == null) || !now.isBefore(eventRegistrationStartAt);
		boolean beforeEnd = (eventRegistrationEndAt == null) || !now.isAfter(eventRegistrationEndAt);
		boolean notFull = (eventCapacity == null) || (participantCount < eventCapacity);
		boolean published = (eventStatus != null) && (eventStatus == 1);
		return published && afterStart && beforeEnd && notFull;
	}

	// ✅ 基本檢核（避免時間關係不合理）
	@jakarta.validation.constraints.AssertTrue(message = "報名開始時間需早於報名截止時間")
	private boolean isRegStartBeforeEnd() {
		return (eventRegistrationStartAt == null || eventRegistrationEndAt == null)
				|| eventRegistrationStartAt.isBefore(eventRegistrationEndAt);
	}

	@jakarta.validation.constraints.AssertTrue(message = "報名截止時間需早於活動開始時間")
	private boolean isRegEndBeforeEventStart() {
		return (eventRegistrationEndAt == null || eventStartDate == null)
				|| eventRegistrationEndAt.isBefore(eventStartDate);
	}

	@PrePersist
	void prePersist() {
		LocalDateTime now = LocalDateTime.now();
		this.eventCreatedAt = now;
		this.eventUpdatedAt = now;
	}

	@PreUpdate
	void preUpdate() {
		this.eventUpdatedAt = LocalDateTime.now();
	}

	// 為相容性，提供 image getter/setter
	public byte[] getEventImage() {
		return this.eventImage;
	}

	public void setEventImage(byte[] fileName) {
		this.eventImage = fileName;
	}

}
