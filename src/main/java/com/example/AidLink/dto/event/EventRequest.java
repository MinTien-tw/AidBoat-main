package com.example.AidLink.dto.event;

import lombok.Data;

@Data
public class EventRequest {
    private String eventTitle;
    private String eventDescription;
    private String eventLocation;

    private String eventStartDate;
    private String eventEndDate;

    private String eventRegistrationStartAt;
    private String eventRegistrationEndAt;

    private Integer eventCapacity; // 人數上限
    private Boolean allowWaitlist; // 是否開放候補
    private Integer waitlistCapacity; // 候補人數上限 (可為 null)

    private Integer eventStatus;
}
