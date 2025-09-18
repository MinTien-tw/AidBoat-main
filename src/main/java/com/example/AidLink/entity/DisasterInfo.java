package com.example.AidLink.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "disaster_info")
public class DisasterInfo {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "disaster_type", nullable = false)
    private String disasterType; // 災害類型：豪雨、地震、颱風、寒流等
    
    @Column(name = "title", nullable = false)
    private String title; // 災害標題
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description; // 災害描述
    
    @Column(name = "location", nullable = false)
    private String location; // 影響地區
    
    @Column(name = "county")
    private String county; // 縣市
    
    @Column(name = "longitude")
    private Double longitude; // 經度
    
    @Column(name = "latitude")
    private Double latitude; // 緯度
    
    @Column(name = "risk_level", nullable = false)
    private String riskLevel; // 風險等級：低、中、高、極高
    
    @Column(name = "severity_level")
    private String severityLevel; // 災害等級：輕微、中等、嚴重、緊急
    
    @Column(name = "data_source")
    private String dataSource; // 資料來源：CWA API
    
    @Column(name = "api_response", columnDefinition = "TEXT")
    private String apiResponse; // 原始API回應資料
    
    @Column(name = "is_active")
    private Boolean isActive = true; // 是否仍有效
    
    @Column(name = "created_at")
    private LocalDateTime createdAt; // 建立時間
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt; // 更新時間
    
    @Column(name = "expiry_date")
    private LocalDateTime expiryDate; // 失效時間
    
    // 建構函數
    public DisasterInfo() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getDisasterType() {
        return disasterType;
    }
    
    public void setDisasterType(String disasterType) {
        this.disasterType = disasterType;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public String getCounty() {
        return county;
    }
    
    public void setCounty(String county) {
        this.county = county;
    }
    
    public Double getLongitude() {
        return longitude;
    }
    
    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }
    
    public Double getLatitude() {
        return latitude;
    }
    
    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }
    
    public String getRiskLevel() {
        return riskLevel;
    }
    
    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }
    
    public String getSeverityLevel() {
        return severityLevel;
    }
    
    public void setSeverityLevel(String severityLevel) {
        this.severityLevel = severityLevel;
    }
    
    public String getDataSource() {
        return dataSource;
    }
    
    public void setDataSource(String dataSource) {
        this.dataSource = dataSource;
    }
    
    public String getApiResponse() {
        return apiResponse;
    }
    
    public void setApiResponse(String apiResponse) {
        this.apiResponse = apiResponse;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public LocalDateTime getExpiryDate() {
        return expiryDate;
    }
    
    public void setExpiryDate(LocalDateTime expiryDate) {
        this.expiryDate = expiryDate;
    }
    
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    // 檢查災害資訊是否仍有效
    public boolean isDisasterActive() {
        if (!isActive) return false;
        if (expiryDate == null) return true;
        return LocalDateTime.now().isBefore(expiryDate);
    }
    
    // 取得風險等級的數值
    public int getRiskValue() {
        switch (riskLevel) {
            case "低": return 1;
            case "中": return 2;
            case "高": return 3;
            case "極高": return 4;
            default: return 1;
        }
    }
    
    // 取得災害等級的數值
    public int getSeverityValue() {
        switch (severityLevel) {
            case "輕微": return 1;
            case "中等": return 2;
            case "嚴重": return 3;
            case "緊急": return 4;
            default: return 1;
        }
    }
}
