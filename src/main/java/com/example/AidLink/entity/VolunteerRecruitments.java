package com.example.AidLink.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "volunteer_recruitments")
public class VolunteerRecruitments {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200, columnDefinition = "nvarchar(200)")
    private String title;

    @Column(columnDefinition = "nvarchar(max)")
    private String description;

    @Column(length = 500, columnDefinition = "nvarchar(500)")
    private String location;

    @Column(name = "recruit_number", nullable = false)
    private int recruitNumber;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Column(name = "created_by", nullable = false, columnDefinition = "char(36)")
    private String createdBy;
}
