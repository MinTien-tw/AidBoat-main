package com.example.AidLink.dto.event;

import com.example.AidLink.entity.ParticipantStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class EventParticipantDTO {

    private Integer id; // 報名紀錄 ID
    private String fullname; // 姓名
    private String email; // Email
    private String phone; // 電話
    private String address; // 地址
    private ParticipantStatus status;// 狀態（JOINED / CANCELED）
    private boolean waiting; // 是否候補
    private String joinTime; // 報名時間

    // 必須跟 JPQL 順序完全一致的建構子
    public EventParticipantDTO(Integer id, String fullname, String email,
            String phone, String address,
            ParticipantStatus status, boolean waiting,
            LocalDateTime joinTime) {
        this.id = id;
        this.fullname = fullname;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.status = status;
        this.waiting = waiting;
        this.joinTime = (joinTime == null) ? "-" : joinTime.toString();
    }

    public EventParticipantDTO() {
    }
}
