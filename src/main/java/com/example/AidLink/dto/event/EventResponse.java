package com.example.AidLink.dto.event;

import com.example.AidLink.entity.Event;
import lombok.Data;

import java.time.format.DateTimeFormatter;
import java.util.Base64;

@Data
public class EventResponse {

    private Integer eventId;
    private String eventTitle;
    private String eventDescription;
    private String eventLocation;

    private String eventStartDate; // yyyy-MM-dd HH:mm
    private String eventEndDate; // yyyy-MM-dd HH:mm
    private String eventRegistrationStartAt; // yyyy-MM-dd HH:mm
    private String eventRegistrationEndAt; // yyyy-MM-dd HH:mm (← 統一命名)

    private String userFullName;

    private Integer eventCapacity;
    private Integer eventStatus;
    private String eventCreatedAt; // yyyy-MM-dd HH:mm
    private String eventUpdatedAt; // yyyy-MM-dd HH:mm

    // 供前端 <img :src="`data:${photoType};base64,${photo}`">
    private String photo; // 活動圖片 Base64
    private String photoType; // ex: image/jpeg

    // 表格需要的統計 / 候補設定
    private Integer participantCount; // 目前正式人數 (JOINED, waiting=false)
    private Integer waitingCount; // 目前候補人數 (JOINED, waiting=true)
    private Boolean allowWaitlist; // 是否開放候補
    private Integer waitlistCapacity; // 候補上限 (0 或 null = 不限制)

    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static EventResponse fromEntity(Event event) {
        EventResponse r = new EventResponse();

        r.setEventId(event.getEventId());
        r.setEventTitle(event.getEventTitle());
        r.setEventDescription(event.getEventDescription());
        r.setEventLocation(event.getEventLocation());

        r.setEventStartDate(event.getEventStartDate() == null ? "" : event.getEventStartDate().format(F));
        r.setEventEndDate(event.getEventEndDate() == null ? "" : event.getEventEndDate().format(F));
        r.setEventRegistrationStartAt(
                event.getEventRegistrationStartAt() == null ? "" : event.getEventRegistrationStartAt().format(F));
        r.setEventRegistrationEndAt(
                event.getEventRegistrationEndAt() == null ? "" : event.getEventRegistrationEndAt().format(F));

        if (event.getUsers() != null && event.getUsers().getUsersDetail() != null) {
            r.setUserFullName(event.getUsers().getUsersDetail().getFullname());
        } else {
            r.setUserFullName("");
        }

        r.setEventCapacity(event.getEventCapacity());
        r.setEventStatus(event.getEventStatus());
        r.setEventCreatedAt(event.getEventCreatedAt() == null ? "" : event.getEventCreatedAt().format(F));
        r.setEventUpdatedAt(event.getEventUpdatedAt() == null ? "" : event.getEventUpdatedAt().format(F));

        // 活動圖片
        if (event.getEventImage() != null && event.getEventImage().length > 0) {
            r.setPhoto(Base64.getEncoder().encodeToString(event.getEventImage()));
            r.setPhotoType("image/jpeg"); // 若你有實際 mime type 欄位，改成取欄位
        } else {
            r.setPhoto(null);
            r.setPhotoType(null);
        }

        // 候補設定（若 Event 有對應欄位就帶上；沒有也可留 null）
        // r.setAllowWaitlist(event.getAllowWaitlist());
        // r.setWaitlistCapacity(event.getWaitlistCapacity());

        return r;
    }

    /** 方便 Service 在組列表時，補上統計數字後回傳 */
    public EventResponse withCounts(Integer participantCount, Integer waitingCount) {
        this.participantCount = participantCount == null ? 0 : participantCount;
        this.waitingCount = waitingCount == null ? 0 : waitingCount;
        return this;
    }

    /** 方便 Service 一次補上候補設定（若有） */
    public EventResponse withWaitlist(Boolean allow, Integer capacity) {
        this.allowWaitlist = allow;
        this.waitlistCapacity = capacity;
        return this;
    }
}
