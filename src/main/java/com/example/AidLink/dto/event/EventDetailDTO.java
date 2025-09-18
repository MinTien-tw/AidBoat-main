package com.example.AidLink.dto.event;

import com.example.AidLink.entity.Event;
import com.example.AidLink.entity.UsersDetail;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;

@Getter
@Setter
public class EventDetailDTO {

    // 活動資訊
    private Integer eventId;
    private String eventTitle;
    private String eventDescription;
    private String eventLocation;
    private String eventRegistrationStartAt;
    private String eventRegistrationEndAt;
    private String eventStartDate;
    private String eventEndDate;

    // 活動圖片（Base64 與型別，供前端 <img src="data:${photoType};base64,${photo}">）
    private String photo; // Base64
    private String photoType; // e.g. "image/jpeg"

    // 慈善團體資訊
    private String organizerName;
    private String organizerEmail;
    private String organizerPhone;
    private String organizerAddress;
    private String organizerPhoto; // 主辦方圖片 Base64（若有）
    private String organizerPhotoType; // e.g. "image/jpeg"

    // 報名/候補統計與設定
    private boolean joined; // 當前使用者是否已報名(JOINED)
    private int participantCount; // 目前正式人數(JOINED, waiting=false)
    private int waitingCount; // 目前候補人數(JOINED, waiting=true)

    private Integer eventCapacity; // 名額上限（可為 null）
    private Boolean allowWaitlist; // 是否開放候補
    private Integer waitlistCapacity; // 候補上限（0 或 null 表示不限制）

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public EventDetailDTO(Event event, UsersDetail organizerDetail) {
        if (event == null)
            throw new IllegalArgumentException("Event 不能為 null");

        // 活動基本資料
        this.eventId = event.getEventId();
        this.eventTitle = event.getEventTitle();
        this.eventDescription = event.getEventDescription();
        this.eventLocation = event.getEventLocation();
        this.eventStartDate = formatDate(event.getEventStartDate());
        this.eventEndDate = formatDate(event.getEventEndDate());
        this.eventRegistrationStartAt = formatDate(event.getEventRegistrationStartAt());
        this.eventRegistrationEndAt = formatDate(event.getEventRegistrationEndAt());

        // 圖片（活動）
        if (event.getEventImage() != null && event.getEventImage().length > 0) {
            this.photo = Base64.getEncoder().encodeToString(event.getEventImage());
            this.photoType = "image/jpeg"; // 依實際儲存型別調整
        } else {
            this.photo = null;
            this.photoType = null;
        }

        // 主辦方資訊
        if (organizerDetail != null) {
            this.organizerName = defaultIfBlank(organizerDetail.getFullname(), "未知主辦方");
            this.organizerEmail = defaultIfBlank(organizerDetail.getEmail(), "未提供");
            this.organizerPhone = defaultIfBlank(organizerDetail.getPhone(), "未提供");
            this.organizerAddress = defaultIfBlank(organizerDetail.getAddress(), "未提供");

            if (organizerDetail.getPicture() != null && organizerDetail.getPicture().length > 0) {
                this.organizerPhoto = Base64.getEncoder().encodeToString(organizerDetail.getPicture());
                this.organizerPhotoType = "image/jpeg"; // 依實際型別調整
            } else {
                this.organizerPhoto = null;
                this.organizerPhotoType = null;
            }
        } else {
            this.organizerName = "未知主辦方";
            this.organizerEmail = "未提供";
            this.organizerPhone = "未提供";
            this.organizerAddress = "未提供";
            this.organizerPhoto = null;
            this.organizerPhotoType = null;
        }

        // 這三個欄位由 Service/Controller 計算後 set：
        // this.joined = false;
        // this.participantCount = 0;
        // this.waitingCount = 0;

        // 容量與候補設定（若 Event 已加欄位）
        this.eventCapacity = event.getEventCapacity();
        // 若你在 Event 有加 allowWaitlist / waitlistCapacity，請取消下面兩行的註解：
        // this.allowWaitlist = event.getAllowWaitlist();
        // this.waitlistCapacity = event.getWaitlistCapacity();
    }

    private String formatDate(LocalDateTime dt) {
        return dt != null ? dt.format(DATE_FORMAT) : null;
    }

    private String defaultIfBlank(String v, String def) {
        return (v != null && !v.trim().isEmpty()) ? v : def;
    }
}
