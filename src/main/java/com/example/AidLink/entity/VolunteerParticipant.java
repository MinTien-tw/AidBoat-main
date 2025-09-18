package com.example.AidLink.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "volunteer_participants", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "volunteer_id", "user_id" }) })
public class VolunteerParticipant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 對應 VolunteerRecruitments 的 id
    @Column(name = "volunteer_id", nullable = false)
    private Long volunteerId;

    // 報名的使用者
    @Column(name = "user_id", nullable = false, columnDefinition = "char(36)")
    private UUID userId;

    // 報名時間
    @Column(name = "participate_time", nullable = false)
    private LocalDateTime participateTime;

    // 可選：報名備註或留言
    @Column(name = "note", columnDefinition = "nvarchar(500)")
    private String note;
}
