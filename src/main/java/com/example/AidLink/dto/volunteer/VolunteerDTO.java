package com.example.AidLink.dto.volunteer;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VolunteerDTO {
    private Long id;
    private String title;
    private String description;
    private String location;
    private int recruitNumber;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String createdBy;
}