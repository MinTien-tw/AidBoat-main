package com.example.AidLink.repository;

import com.example.AidLink.entity.DisasterInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DisasterInfoRepository extends JpaRepository<DisasterInfo, Long> {
    
    /**
     * 根據災害類型查詢
     */
    List<DisasterInfo> findByDisasterType(String disasterType);
    
    /**
     * 根據風險等級查詢
     */
    List<DisasterInfo> findByRiskLevel(String riskLevel);
    
    /**
     * 根據災害等級查詢
     */
    List<DisasterInfo> findBySeverityLevel(String severityLevel);
    
    /**
     * 根據地區查詢
     */
    List<DisasterInfo> findByLocationContaining(String location);
    
    /**
     * 根據縣市查詢
     */
    List<DisasterInfo> findByCounty(String county);
    
    /**
     * 查詢仍有效的災害資訊
     */
    List<DisasterInfo> findByIsActiveTrue();
    
    /**
     * 查詢已失效的災害資訊
     */
    List<DisasterInfo> findByIsActiveFalse();
    
    /**
     * 根據災害類型查詢仍有效的災害資訊
     */
    List<DisasterInfo> findByDisasterTypeAndIsActiveTrue(String disasterType);
    
    /**
     * 根據風險等級查詢仍有效的災害資訊
     */
    List<DisasterInfo> findByRiskLevelAndIsActiveTrue(String riskLevel);
    
    /**
     * 根據地區查詢仍有效的災害資訊
     */
    List<DisasterInfo> findByLocationContainingAndIsActiveTrue(String location);
    
    /**
     * 查詢即將失效的災害資訊（24小時內）
     */
    @Query("SELECT d FROM DisasterInfo d WHERE d.expiryDate <= :futureTime AND d.isActive = true")
    List<DisasterInfo> findExpiringDisasters(@Param("futureTime") LocalDateTime futureTime);
    
    /**
     * 查詢高風險災害資訊
     */
    @Query("SELECT d FROM DisasterInfo d WHERE d.riskLevel IN ('高', '極高') AND d.isActive = true ORDER BY d.updatedAt DESC")
    List<DisasterInfo> findHighRiskDisasters();
    
    /**
     * 查詢緊急災害資訊
     */
    @Query("SELECT d FROM DisasterInfo d WHERE d.severityLevel = '緊急' AND d.isActive = true ORDER BY d.updatedAt DESC")
    List<DisasterInfo> findEmergencyDisasters();
    
    /**
     * 根據災害類型和地區查詢
     */
    List<DisasterInfo> findByDisasterTypeAndLocationContaining(String disasterType, String location);
    
    /**
     * 根據災害類型和風險等級查詢
     */
    List<DisasterInfo> findByDisasterTypeAndRiskLevel(String disasterType, String riskLevel);
    
    /**
     * 查詢最近更新的災害資訊
     */
    @Query("SELECT d FROM DisasterInfo d WHERE d.isActive = true ORDER BY d.updatedAt DESC")
    List<DisasterInfo> findRecentDisasters();
    
    /**
     * 根據災害類型查詢最近更新的災害資訊
     */
    @Query("SELECT d FROM DisasterInfo d WHERE d.disasterType = :disasterType AND d.isActive = true ORDER BY d.updatedAt DESC")
    List<DisasterInfo> findRecentDisastersByType(@Param("disasterType") String disasterType);
    
    /**
     * 查詢特定時間範圍內的災害資訊
     */
    @Query("SELECT d FROM DisasterInfo d WHERE d.createdAt BETWEEN :startTime AND :endTime AND d.isActive = true ORDER BY d.createdAt DESC")
    List<DisasterInfo> findDisastersByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    /**
     * 統計各災害類型的數量
     */
    @Query("SELECT d.disasterType, COUNT(d) FROM DisasterInfo d WHERE d.isActive = true GROUP BY d.disasterType")
    List<Object[]> countDisastersByType();
    
    /**
     * 統計各風險等級的數量
     */
    @Query("SELECT d.riskLevel, COUNT(d) FROM DisasterInfo d WHERE d.isActive = true GROUP BY d.riskLevel")
    List<Object[]> countDisastersByRiskLevel();
    
    /**
     * 統計各縣市的災害數量
     */
    @Query("SELECT d.county, COUNT(d) FROM DisasterInfo d WHERE d.isActive = true GROUP BY d.county")
    List<Object[]> countDisastersByCounty();
    
    /**
     * 刪除已失效的災害資訊
     */
    @Query("DELETE FROM DisasterInfo d WHERE d.expiryDate < :currentTime")
    void deleteExpiredDisasters(@Param("currentTime") LocalDateTime currentTime);
    
    /**
     * 統計有效的災害資訊總數
     */
    Long countByIsActiveTrue();
    
    /**
     * 統計特定風險等級的災害資訊數量
     */
    Long countByRiskLevelInAndIsActiveTrue(List<String> riskLevels);
    
    /**
     * 統計特定災害等級的災害資訊數量
     */
    Long countBySeverityLevelAndIsActiveTrue(String severityLevel);
    
    /**
     * 查詢所有不重複的地區
     */
    @Query("SELECT DISTINCT d.location FROM DisasterInfo d WHERE d.location IS NOT NULL AND d.location != ''")
    List<String> findDistinctLocations();
    
    /**
     * 統計特定地區的有效災害數量
     */
    Long countByLocationAndIsActiveTrue(String location);
    
    /**
     * 統計特定地區和風險等級的有效災害數量
     */
    Long countByLocationAndRiskLevelAndIsActiveTrue(String location, String riskLevel);
    
    /**
     * 查詢特定地區的最後更新時間
     */
    @Query("SELECT MAX(d.updatedAt) FROM DisasterInfo d WHERE d.location = :location")
    LocalDateTime findLastUpdateByLocation(@Param("location") String location);
    
    /**
     * 統計特定地區和時間範圍內的災害數量
     */
    @Query("SELECT COUNT(d) FROM DisasterInfo d WHERE d.location = :location AND d.createdAt BETWEEN :startTime AND :endTime")
    Long countByLocationAndTimeRange(@Param("location") String location, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    /**
     * 統計最近創建的災害資訊數量
     */
    @Query("SELECT COUNT(d) FROM DisasterInfo d WHERE d.createdAt > :date")
    Long countByCreatedAtAfter(@Param("date") LocalDateTime date);
}
