package com.example.AidLink.dto.volunteer;

public class JoinVolunteerRequest {
    private Long volunteerId;
    private String note; // 可選

    public Long getVolunteerId() {
        return volunteerId;
    }

    public void setVolunteerId(Long volunteerId) {
        this.volunteerId = volunteerId;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
