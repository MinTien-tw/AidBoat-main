package com.example.AidLink.dto.demands;

import java.util.List;


import lombok.Data;

@Data
public class DemandUpdate {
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

    private List<DemandItemUpdate> demandItems;

    @Data
    public static class DemandItemUpdate {
        // 回應時，除了 ID，也一併帶上物資名稱
        private Integer itemId;
        private String itemName; // 物資名稱
        private Integer neededQuantity;
        private Integer receivedQuantity;
        private String unit;
    }
}
