package com.example.AidLink.dto.demands;

import lombok.Data;
import java.util.Date;
import java.util.List;

@Data
public class DemandResponse {
    // Demands 表的欄位
    private Integer id;
    private String title;
    private String fullName;
    private String description;
    private Boolean status;
    private Date start_date;
    private Date end_date;
    private String person;
    private String phone;
    private String email;
    private String address;
    private String image;
    private Date createdAt;
    private Date updatedAt;

    // 巢狀的 DemandItems 列表
    private List<DemandItemResponse> demandItems;

    @Data
    public static class DemandItemResponse {
        // 回應時，除了 ID，也一併帶上物資名稱
        private Integer itemId;
        private String itemName; // 物資名稱
        private Integer neededQuantity;
        private Integer receivedQuantity;
        private String unit;
    }
}