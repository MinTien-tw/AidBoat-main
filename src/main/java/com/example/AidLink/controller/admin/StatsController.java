package com.example.AidLink.controller.admin;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.AidLink.service.StatsService;

@RestController
@RequestMapping("/admin/stats")
public class StatsController {

    @Autowired
    private StatsService statsService;

    /**
     * 取得基本統計數據
     */
    @GetMapping("/basic")
    public ResponseEntity<Map<String, Object>> getBasicStats() {
        try {
            Map<String, Object> stats = statsService.getBasicStats();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "取得統計數據失敗: " + e.getMessage());
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
}
