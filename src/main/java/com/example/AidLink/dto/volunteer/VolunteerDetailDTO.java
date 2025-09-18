package com.example.AidLink.dto.volunteer;

import com.example.AidLink.entity.UsersDetail;
import com.example.AidLink.entity.VolunteerRecruitments;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Getter
@Setter
public class VolunteerDetailDTO {

	// 志工招募活動資訊
	private Long id;
	private String title;
	private String description;
	private String location;
	private int recruitNumber;
	private String startTime;
	private String endTime;

	// 主辦方資訊
	private String organizerName;
	private String organizerEmail;
	private String organizerPhone;
	private String organizerAddress;
	private byte[] organizerPhoto; // 若有圖片或URL

	// 額外欄位
	private boolean joined;
	private int participantCount;

	private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

	public VolunteerDetailDTO(VolunteerRecruitments volunteer, UsersDetail organizerDetail) {
		if (volunteer == null) {
			throw new IllegalArgumentException("VolunteerRecruitments 不能為 null");
		}

		// 活動基本資料
		this.id = volunteer.getId();
		this.title = volunteer.getTitle();
		this.description = volunteer.getDescription();
		this.location = volunteer.getLocation();
		this.recruitNumber = volunteer.getRecruitNumber();
		this.startTime = formatDate(volunteer.getStartTime());
		this.endTime = formatDate(volunteer.getEndTime());

		// 主辦方資訊
		if (organizerDetail != null) {
			this.organizerName = defaultIfNull(organizerDetail.getFullname(), "未知主辦方");
			this.organizerEmail = defaultIfNull(organizerDetail.getEmail(), "未提供");
			this.organizerPhone = defaultIfNull(organizerDetail.getPhone(), "未提供");
			this.organizerAddress = defaultIfNull(organizerDetail.getAddress(), "未提供");
			this.organizerPhoto = organizerDetail.getPicture() != null && organizerDetail.getPicture().length > 0
					? organizerDetail.getPicture()
					: null;
		} else {
			this.organizerName = "未知主辦方";
			this.organizerEmail = "未提供";
			this.organizerPhone = "未提供";
			this.organizerAddress = "未提供";
			this.organizerPhoto = null;
		}

		// 預設報名欄位
		this.joined = false;
		this.participantCount = 0;
	}

	private String formatDate(LocalDateTime dateTime) {
		return (dateTime != null) ? dateTime.format(DATE_FORMAT) : null;
	}

	private String defaultIfNull(String value, String defaultValue) {
		return (value != null && !value.trim().isEmpty()) ? value : defaultValue;
	}
}
