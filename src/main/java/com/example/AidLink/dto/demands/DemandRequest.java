package com.example.AidLink.dto.demands;

import java.util.List;

import lombok.Data;

@Data
public class DemandRequest {
    private Integer id;
    private String title;
    private String description;
    private Boolean status;
    private String start_date;
    private String end_date;
    private String person;
    private String phone;
    private String email;
    private String address;
    private String image;
    private String createdAt;
    private String updatedAt;
    // 巢狀的 DemandItems 列表
    private List<DemandItemRequest> demandItems;

    @Data
    public static class DemandItemRequest {
        // 只需要提供物資的 ID
        private Integer itemId;
        private Integer neededQuantity;
    }
}
