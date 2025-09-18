package com.example.AidLink.dto.demands;

import lombok.Data;

@Data
public class DemandCreate {
    private String title;
    private String description;
    private Boolean status = true;
    private String start_date;
    private String end_date;
    private String person;
    private String phone;
    private String email;
    private String address;
    private String image;
}
