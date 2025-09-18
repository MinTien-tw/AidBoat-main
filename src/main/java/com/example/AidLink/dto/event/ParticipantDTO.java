package com.example.AidLink.dto.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParticipantDTO {
    private Integer id; // event_participants.id
    private String fullname; // UsersDetail.fullname
    private String email; // UsersDetail.email
    private String phone; // UsersDetail.phone
    private String address; // UsersDetail.address
    private String status; // JOINED / CANCELED / WAITING
    private Boolean waitlist; // 是否候補 (true=候補, false=正式, 可選)
    private LocalDateTime joinTime; // event_participants.participate_time
}
