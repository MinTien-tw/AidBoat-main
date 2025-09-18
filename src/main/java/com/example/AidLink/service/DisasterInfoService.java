package com.example.AidLink.service;

import com.example.AidLink.entity.DisasterInfo;
import com.example.AidLink.repository.DisasterInfoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

@Service
public class DisasterInfoService {
    
    private static final Logger logger = LoggerFactory.getLogger(DisasterInfoService.class);
    
    @Autowired
    private DisasterInfoRepository disasterInfoRepository;
    
    @Autowired
    private CwaApiService cwaApiService;
    
    /**
     * 取得所有有效的災害資訊
     */
    public List<DisasterInfo> getAllActiveDisasters() {
        return disasterInfoRepository.findByIsActiveTrue();
    }
    
    /**
     * 根據ID取得災害資訊
     */
    public Optional<DisasterInfo> getDisasterById(Long id) {
        return disasterInfoRepository.findById(id);
    }
    
    /**
     * 根據災害類型取得災害資訊
     */
    public List<DisasterInfo> getDisastersByType(String disasterType) {
        return disasterInfoRepository.findByDisasterTypeAndIsActiveTrue(disasterType);
    }
    
    /**
     * 根據風險等級取得災害資訊
     */
    public List<DisasterInfo> getDisastersByRiskLevel(String riskLevel) {
        return disasterInfoRepository.findByRiskLevelAndIsActiveTrue(riskLevel);
    }
    
    /**
     * 根據地區取得災害資訊
     */
    public List<DisasterInfo> getDisastersByLocation(String location) {
        return disasterInfoRepository.findByLocationContainingAndIsActiveTrue(location);
    }
    
    /**
     * 取得高風險災害資訊
     */
    public List<DisasterInfo> getHighRiskDisasters() {
        return disasterInfoRepository.findHighRiskDisasters();
    }
    
    /**
     * 取得緊急災害資訊
     */
    public List<DisasterInfo> getEmergencyDisasters() {
        return disasterInfoRepository.findEmergencyDisasters();
    }
    
    /**
     * 取得最近更新的災害資訊
     */
    public List<DisasterInfo> getRecentDisasters() {
        return disasterInfoRepository.findRecentDisasters();
    }
    
    /**
     * 根據災害類型取得最近更新的災害資訊
     */
    public List<DisasterInfo> getRecentDisastersByType(String disasterType) {
        return disasterInfoRepository.findRecentDisastersByType(disasterType);
    }
    
    /**
     * 取得特定時間範圍內的災害資訊
     */
    public List<DisasterInfo> getDisastersByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return disasterInfoRepository.findDisastersByTimeRange(startTime, endTime);
    }
    
    /**
     * 手動更新災害資訊（從中央氣象局API）
     */
    @Transactional
    public void updateDisasterInfoFromApi() {
        try {
            logger.info("開始從中央氣象局API更新災害資訊...");
            
            // 取得所有災害資訊
            List<DisasterInfo> apiDisasters = cwaApiService.getAllDisasterInfo();
            
            // 處理每個災害資訊
            for (DisasterInfo apiDisaster : apiDisasters) {
                // 檢查是否已存在相同的災害資訊
                DisasterInfo existingDisaster = findExistingDisaster(apiDisaster);
                
                if (existingDisaster != null) {
                    // 更新現有災害資訊
                    updateExistingDisaster(existingDisaster, apiDisaster);
                } else {
                    // 新增災害資訊
                    disasterInfoRepository.save(apiDisaster);
                    logger.info("新增災害資訊: {}", apiDisaster.getTitle());
                }
            }
            
            // 清理已失效的災害資訊
            cleanupExpiredDisasters();
            
            logger.info("災害資訊更新完成，共處理 {} 筆資料", apiDisasters.size());
            
        } catch (Exception e) {
            logger.error("更新災害資訊時發生錯誤: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 自動更新災害資訊（每小時執行一次）
     */
    @Scheduled(fixedRate = 3600000) // 1小時 = 3600000毫秒
    public void autoUpdateDisasterInfo() {
        logger.info("執行自動更新災害資訊...");
        updateDisasterInfoFromApi();
    }
    
    /**
     * 清理已失效的災害資訊（每天執行一次）
     */
    @Scheduled(cron = "0 0 2 * * ?") // 每天凌晨2點執行
    public void cleanupExpiredDisasters() {
        try {
            logger.info("開始清理已失效的災害資訊...");
            
            LocalDateTime currentTime = LocalDateTime.now();
            List<DisasterInfo> expiringDisasters = disasterInfoRepository.findExpiringDisasters(currentTime);
            
            for (DisasterInfo disaster : expiringDisasters) {
                disaster.setIsActive(false);
                disasterInfoRepository.save(disaster);
                logger.info("標記災害資訊為無效: {}", disaster.getTitle());
            }
            
            logger.info("清理完成，共處理 {} 筆已失效的災害資訊", expiringDisasters.size());
            
        } catch (Exception e) {
            logger.error("清理已失效災害資訊時發生錯誤: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 手動清理已失效的災害資訊
     */
    @Transactional
    public void manualCleanupExpiredDisasters() {
        cleanupExpiredDisasters();
    }
    
    /**
     * 取得災害統計資訊
     */
    public DisasterStatistics getDisasterStatistics() {
        DisasterStatistics stats = new DisasterStatistics();
        
        // 統計各災害類型的數量
        List<Object[]> typeCounts = disasterInfoRepository.countDisastersByType();
        for (Object[] count : typeCounts) {
            String type = (String) count[0];
            Long countValue = (Long) count[1];
            stats.getTypeCounts().put(type, countValue);
        }
        
        // 統計各風險等級的數量
        List<Object[]> riskCounts = disasterInfoRepository.countDisastersByRiskLevel();
        for (Object[] count : riskCounts) {
            String risk = (String) count[0];
            Long countValue = (Long) count[1];
            stats.getRiskCounts().put(risk, countValue);
        }
        
        // 統計各縣市的災害數量
        List<Object[]> countyCounts = disasterInfoRepository.countDisastersByCounty();
        for (Object[] count : countyCounts) {
            String county = (String) count[0];
            Long countValue = (Long) count[1];
            stats.getCountyCounts().put(county, countValue);
        }
        
        // 總計
        stats.setTotalDisasters(disasterInfoRepository.countByIsActiveTrue());
        stats.setHighRiskCount(disasterInfoRepository.countByRiskLevelInAndIsActiveTrue(List.of("高", "極高")));
        stats.setEmergencyCount(disasterInfoRepository.countBySeverityLevelAndIsActiveTrue("緊急"));
        
        return stats;
    }
    
    
    
    /**
     * 尋找已存在的災害資訊
     */
    private DisasterInfo findExistingDisaster(DisasterInfo apiDisaster) {
        // 根據災害類型、地區和時間範圍尋找
        List<DisasterInfo> existingDisasters = disasterInfoRepository
            .findByDisasterTypeAndLocationContaining(apiDisaster.getDisasterType(), apiDisaster.getLocation());
        
        for (DisasterInfo existing : existingDisasters) {
            // 檢查是否為同一災害（時間相差在1小時內）
            if (Math.abs(java.time.Duration.between(existing.getCreatedAt(), apiDisaster.getCreatedAt()).toHours()) <= 1) {
                return existing;
            }
        }
        
        return null;
    }
    
    /**
     * 更新現有災害資訊
     */
    private void updateExistingDisaster(DisasterInfo existing, DisasterInfo apiDisaster) {
        existing.setDescription(apiDisaster.getDescription());
        existing.setRiskLevel(apiDisaster.getRiskLevel());
        existing.setSeverityLevel(apiDisaster.getSeverityLevel());
        existing.setApiResponse(apiDisaster.getApiResponse());
        existing.setExpiryDate(apiDisaster.getExpiryDate());
        existing.setUpdatedAt(LocalDateTime.now());
        
        disasterInfoRepository.save(existing);
        logger.info("更新災害資訊: {}", existing.getTitle());
    }
    
    /**
     * 災害統計資訊內部類別
     */
    public static class DisasterStatistics {
        private Map<String, Long> typeCounts = new HashMap<>();
        private Map<String, Long> riskCounts = new HashMap<>();
        private Map<String, Long> countyCounts = new HashMap<>();
        private Long totalDisasters;
        private Long highRiskCount;
        private Long emergencyCount;
        
        // Getters and Setters
        public Map<String, Long> getTypeCounts() { return typeCounts; }
        public void setTypeCounts(Map<String, Long> typeCounts) { this.typeCounts = typeCounts; }
        
        public Map<String, Long> getRiskCounts() { return riskCounts; }
        public void setRiskCounts(Map<String, Long> riskCounts) { this.riskCounts = riskCounts; }
        
        public Map<String, Long> getCountyCounts() { return countyCounts; }
        public void setCountyCounts(Map<String, Long> countyCounts) { this.countyCounts = countyCounts; }
        
        public Long getTotalDisasters() { return totalDisasters; }
        public void setTotalDisasters(Long totalDisasters) { this.totalDisasters = totalDisasters; }
        
        public Long getHighRiskCount() { return highRiskCount; }
        public void setHighRiskCount(Long highRiskCount) { this.highRiskCount = highRiskCount; }
        
        public Long getEmergencyCount() { return emergencyCount; }
        public void setEmergencyCount(Long emergencyCount) { this.emergencyCount = emergencyCount; }
    }
    
    /**
     * 取得地區災害統計
     */
    public List<Map<String, Object>> getRegionStatistics() {
        List<Map<String, Object>> regionStats = new ArrayList<>();
        
        try {
            // 取得所有地區的災害統計
            List<String> locations = disasterInfoRepository.findDistinctLocations();
            
            for (String location : locations) {
                Map<String, Object> regionStat = new HashMap<>();
                regionStat.put("location", location);
                
                // 統計各風險等級的數量
                long totalCount = disasterInfoRepository.countByLocationAndIsActiveTrue(location);
                long highRiskCount = disasterInfoRepository.countByLocationAndRiskLevelAndIsActiveTrue(location, "高");
                long mediumRiskCount = disasterInfoRepository.countByLocationAndRiskLevelAndIsActiveTrue(location, "中");
                long lowRiskCount = disasterInfoRepository.countByLocationAndRiskLevelAndIsActiveTrue(location, "低");
                
                regionStat.put("totalCount", totalCount);
                regionStat.put("highRiskCount", highRiskCount);
                regionStat.put("mediumRiskCount", mediumRiskCount);
                regionStat.put("lowRiskCount", lowRiskCount);
                
                // 取得最近更新時間
                LocalDateTime lastUpdate = disasterInfoRepository.findLastUpdateByLocation(location);
                regionStat.put("lastUpdate", lastUpdate);
                
                // 計算趨勢（簡單的趨勢判斷）
                String trend = calculateTrend(location);
                regionStat.put("trend", trend);
                
                regionStats.add(regionStat);
            }
            
            logger.info("成功取得 {} 個地區的災害統計", regionStats.size());
            
        } catch (Exception e) {
            logger.error("取得地區災害統計時發生錯誤: {}", e.getMessage(), e);
        }
        
        return regionStats;
    }
    
    /**
     * 更新災害資訊
     */
    @Transactional
    public DisasterInfo updateDisaster(DisasterInfo disaster) {
        try {
            DisasterInfo existingDisaster = disasterInfoRepository.findById(disaster.getId())
                .orElseThrow(() -> new RuntimeException("災害資訊不存在"));
            
            // 更新欄位
            existingDisaster.setTitle(disaster.getTitle());
            existingDisaster.setDescription(disaster.getDescription());
            existingDisaster.setRiskLevel(disaster.getRiskLevel());
            existingDisaster.setSeverityLevel(disaster.getSeverityLevel());
            existingDisaster.setIsActive(disaster.getIsActive());
            existingDisaster.setUpdatedAt(LocalDateTime.now());
            
            DisasterInfo savedDisaster = disasterInfoRepository.save(existingDisaster);
            logger.info("成功更新災害資訊 ID: {}", savedDisaster.getId());
            
            return savedDisaster;
            
        } catch (Exception e) {
            logger.error("更新災害資訊時發生錯誤: {}", e.getMessage(), e);
            throw new RuntimeException("更新災害資訊失敗: " + e.getMessage());
        }
    }
    
    /**
     * 切換災害狀態
     */
    @Transactional
    public boolean toggleDisasterStatus(Long id) {
        try {
            DisasterInfo disaster = disasterInfoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("災害資訊不存在"));
            
            boolean newStatus = !disaster.getIsActive();
            disaster.setIsActive(newStatus);
            disaster.setUpdatedAt(LocalDateTime.now());
            
            disasterInfoRepository.save(disaster);
            logger.info("成功切換災害狀態 ID: {}, 新狀態: {}", id, newStatus);
            
            return newStatus;
            
        } catch (Exception e) {
            logger.error("切換災害狀態時發生錯誤: {}", e.getMessage(), e);
            throw new RuntimeException("切換災害狀態失敗: " + e.getMessage());
        }
    }
    
    /**
     * 刪除災害資訊
     */
    @Transactional
    public void deleteDisaster(Long id) {
        try {
            DisasterInfo disaster = disasterInfoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("災害資訊不存在"));
            
            disasterInfoRepository.delete(disaster);
            logger.info("成功刪除災害資訊 ID: {}", id);
            
        } catch (Exception e) {
            logger.error("刪除災害資訊時發生錯誤: {}", e.getMessage(), e);
            throw new RuntimeException("刪除災害資訊失敗: " + e.getMessage());
        }
    }
    
    /**
     * 計算地區趨勢
     */
    private String calculateTrend(String location) {
        try {
            // 簡單的趨勢計算：比較最近7天和之前7天的災害數量
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime weekAgo = now.minusDays(7);
            LocalDateTime twoWeeksAgo = now.minusDays(14);
            
            long recentCount = disasterInfoRepository.countByLocationAndTimeRange(location, weekAgo, now);
            long previousCount = disasterInfoRepository.countByLocationAndTimeRange(location, twoWeeksAgo, weekAgo);
            
            if (recentCount > previousCount) {
                return "上升";
            } else if (recentCount < previousCount) {
                return "下降";
            } else {
                return "穩定";
            }
            
        } catch (Exception e) {
            logger.error("計算地區趨勢時發生錯誤: {}", e.getMessage(), e);
            return "穩定";
        }
    }
}
