package com.example.AidLink.controller;

import com.example.AidLink.entity.DisasterInfo;
import com.example.AidLink.service.DisasterInfoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/disasters")
public class DisasterInfoController {
    
    private static final Logger logger = LoggerFactory.getLogger(DisasterInfoController.class);
    
    @Autowired
    private DisasterInfoService disasterInfoService;
    
    /**
     * 取得所有有效的災害資訊
     */
    @GetMapping
    public ResponseEntity<List<DisasterInfo>> getAllDisasters() {
        try {
            List<DisasterInfo> disasters = disasterInfoService.getAllActiveDisasters();
            logger.info("成功取得 {} 筆災害資訊", disasters.size());
            return ResponseEntity.ok(disasters);
        } catch (Exception e) {
            logger.error("取得災害資訊時發生錯誤: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 根據ID取得災害資訊
     */
    @GetMapping("/{id}")
    public ResponseEntity<DisasterInfo> getDisasterById(@PathVariable Long id) {
        try {
            return disasterInfoService.getDisasterById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            logger.error("根據ID取得災害資訊時發生錯誤: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 根據災害類型取得災害資訊
     */
    @GetMapping("/type/{disasterType}")
    public ResponseEntity<List<DisasterInfo>> getDisastersByType(@PathVariable String disasterType) {
        try {
            List<DisasterInfo> disasters = disasterInfoService.getDisastersByType(disasterType);
            logger.info("成功取得 {} 筆 {} 類型災害資訊", disasters.size(), disasterType);
            return ResponseEntity.ok(disasters);
        } catch (Exception e) {
            logger.error("根據類型取得災害資訊時發生錯誤: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 根據風險等級取得災害資訊
     */
    @GetMapping("/risk/{riskLevel}")
    public ResponseEntity<List<DisasterInfo>> getDisastersByRiskLevel(@PathVariable String riskLevel) {
        try {
            List<DisasterInfo> disasters = disasterInfoService.getDisastersByRiskLevel(riskLevel);
            logger.info("成功取得 {} 筆 {} 風險等級災害資訊", disasters.size(), riskLevel);
            return ResponseEntity.ok(disasters);
        } catch (Exception e) {
            logger.error("根據風險等級取得災害資訊時發生錯誤: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 根據地區取得災害資訊
     */
    @GetMapping("/location")
    public ResponseEntity<List<DisasterInfo>> getDisastersByLocation(@RequestParam String location) {
        try {
            List<DisasterInfo> disasters = disasterInfoService.getDisastersByLocation(location);
            logger.info("成功取得 {} 筆 {} 地區災害資訊", disasters.size(), location);
            return ResponseEntity.ok(disasters);
        } catch (Exception e) {
            logger.error("根據地區取得災害資訊時發生錯誤: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 取得高風險災害資訊
     */
    @GetMapping("/high-risk")
    public ResponseEntity<List<DisasterInfo>> getHighRiskDisasters() {
        try {
            List<DisasterInfo> disasters = disasterInfoService.getHighRiskDisasters();
            logger.info("成功取得 {} 筆高風險災害資訊", disasters.size());
            return ResponseEntity.ok(disasters);
        } catch (Exception e) {
            logger.error("取得高風險災害資訊時發生錯誤: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 取得緊急災害資訊
     */
    @GetMapping("/emergency")
    public ResponseEntity<List<DisasterInfo>> getEmergencyDisasters() {
        try {
            List<DisasterInfo> disasters = disasterInfoService.getEmergencyDisasters();
            logger.info("成功取得 {} 筆緊急災害資訊", disasters.size());
            return ResponseEntity.ok(disasters);
        } catch (Exception e) {
            logger.error("取得緊急災害資訊時發生錯誤: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 取得最近更新的災害資訊
     */
    @GetMapping("/recent")
    public ResponseEntity<List<DisasterInfo>> getRecentDisasters() {
        try {
            List<DisasterInfo> disasters = disasterInfoService.getRecentDisasters();
            logger.info("成功取得 {} 筆最近更新的災害資訊", disasters.size());
            return ResponseEntity.ok(disasters);
        } catch (Exception e) {
            logger.error("取得最近更新的災害資訊時發生錯誤: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 根據災害類型取得最近更新的災害資訊
     */
    @GetMapping("/recent/{disasterType}")
    public ResponseEntity<List<DisasterInfo>> getRecentDisastersByType(@PathVariable String disasterType) {
        try {
            List<DisasterInfo> disasters = disasterInfoService.getRecentDisastersByType(disasterType);
            logger.info("成功取得 {} 筆最近更新的 {} 類型災害資訊", disasters.size(), disasterType);
            return ResponseEntity.ok(disasters);
        } catch (Exception e) {
            logger.error("根據類型取得最近更新的災害資訊時發生錯誤: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 取得特定時間範圍內的災害資訊
     */
    @GetMapping("/time-range")
    public ResponseEntity<List<DisasterInfo>> getDisastersByTimeRange(
            @RequestParam String startTime,
            @RequestParam String endTime) {
        try {
            LocalDateTime start = LocalDateTime.parse(startTime);
            LocalDateTime end = LocalDateTime.parse(endTime);
            
            List<DisasterInfo> disasters = disasterInfoService.getDisastersByTimeRange(start, end);
            logger.info("成功取得 {} 筆時間範圍內的災害資訊", disasters.size());
            return ResponseEntity.ok(disasters);
        } catch (Exception e) {
            logger.error("根據時間範圍取得災害資訊時發生錯誤: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * 手動更新災害資訊（從中央氣象局API）
     */
    @PostMapping("/update-from-api")
    public ResponseEntity<Map<String, Object>> updateDisasterInfoFromApi() {
        try {
            logger.info("開始手動更新災害資訊...");
            disasterInfoService.updateDisasterInfoFromApi();
            
            Map<String, Object> response = Map.of(
                "message", "災害資訊更新成功",
                "timestamp", LocalDateTime.now(),
                "status", "success"
            );
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("手動更新災害資訊時發生錯誤: {}", e.getMessage(), e);
            
            Map<String, Object> response = Map.of(
                "message", "災害資訊更新失敗: " + e.getMessage(),
                "timestamp", LocalDateTime.now(),
                "status", "error"
            );
            
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 手動清理已失效的災害資訊
     */
    @PostMapping("/cleanup-expired")
    public ResponseEntity<Map<String, Object>> cleanupExpiredDisasters() {
        try {
            logger.info("開始手動清理已失效的災害資訊...");
            disasterInfoService.manualCleanupExpiredDisasters();
            
            Map<String, Object> response = Map.of(
                "message", "已失效災害資訊清理成功",
                "timestamp", LocalDateTime.now(),
                "status", "success"
            );
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("手動清理已失效災害資訊時發生錯誤: {}", e.getMessage(), e);
            
            Map<String, Object> response = Map.of(
                "message", "已失效災害資訊清理失敗: " + e.getMessage(),
                "timestamp", LocalDateTime.now(),
                "status", "error"
            );
            
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 取得災害統計資訊
     */
    @GetMapping("/statistics")
    public ResponseEntity<DisasterInfoService.DisasterStatistics> getDisasterStatistics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String type) {
        try {
            DisasterInfoService.DisasterStatistics stats = disasterInfoService.getDisasterStatistics();
            logger.info("成功取得災害統計資訊");
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            logger.error("取得災害統計資訊時發生錯誤: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 取得地區災害統計
     */
    @GetMapping("/region-statistics")
    public ResponseEntity<List<Map<String, Object>>> getRegionStatistics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            List<Map<String, Object>> regionStats = disasterInfoService.getRegionStatistics();
            logger.info("成功取得地區災害統計");
            return ResponseEntity.ok(regionStats);
        } catch (Exception e) {
            logger.error("取得地區災害統計時發生錯誤: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 更新災害資訊
     */
    @PutMapping("/{id}")
    public ResponseEntity<DisasterInfo> updateDisaster(@PathVariable Long id, @RequestBody DisasterInfo disaster) {
        try {
            disaster.setId(id);
            DisasterInfo updatedDisaster = disasterInfoService.updateDisaster(disaster);
            logger.info("成功更新災害資訊 ID: {}", id);
            return ResponseEntity.ok(updatedDisaster);
        } catch (Exception e) {
            logger.error("更新災害資訊時發生錯誤: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 切換災害狀態
     */
    @PatchMapping("/{id}/toggle-status")
    public ResponseEntity<Map<String, Object>> toggleDisasterStatus(@PathVariable Long id) {
        try {
            boolean newStatus = disasterInfoService.toggleDisasterStatus(id);
            Map<String, Object> response = Map.of(
                "message", "災害狀態更新成功",
                "newStatus", newStatus,
                "timestamp", LocalDateTime.now(),
                "status", "success"
            );
            logger.info("成功切換災害狀態 ID: {}, 新狀態: {}", id, newStatus);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("切換災害狀態時發生錯誤: {}", e.getMessage(), e);
            Map<String, Object> response = Map.of(
                "message", "災害狀態更新失敗: " + e.getMessage(),
                "timestamp", LocalDateTime.now(),
                "status", "error"
            );
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 刪除災害資訊
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteDisaster(@PathVariable Long id) {
        try {
            disasterInfoService.deleteDisaster(id);
            Map<String, Object> response = Map.of(
                "message", "災害資訊刪除成功",
                "timestamp", LocalDateTime.now(),
                "status", "success"
            );
            logger.info("成功刪除災害資訊 ID: {}", id);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("刪除災害資訊時發生錯誤: {}", e.getMessage(), e);
            Map<String, Object> response = Map.of(
                "message", "災害資訊刪除失敗: " + e.getMessage(),
                "timestamp", LocalDateTime.now(),
                "status", "error"
            );
            return ResponseEntity.internalServerError().body(response);
        }
    }
    

    
    /**
     * 測試中央氣象局API連線
     */
    @GetMapping("/test-api")
    public ResponseEntity<Map<String, Object>> testCwaApi() {
        try {
            logger.info("開始測試中央氣象局API連線...");
            
            // 嘗試取得天氣預報資料
            List<DisasterInfo> weatherData = disasterInfoService.getDisastersByType("天氣預報");
            
            Map<String, Object> response = Map.of(
                "message", "中央氣象局API連線測試成功",
                "timestamp", LocalDateTime.now(),
                "status", "success",
                "dataCount", weatherData.size()
            );
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("測試中央氣象局API連線時發生錯誤: {}", e.getMessage(), e);
            
            Map<String, Object> response = Map.of(
                "message", "中央氣象局API連線測試失敗: " + e.getMessage(),
                "timestamp", LocalDateTime.now(),
                "status", "error"
            );
            
            return ResponseEntity.internalServerError().body(response);
        }
    }
}
