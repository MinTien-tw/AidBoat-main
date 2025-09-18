package com.example.AidLink.controller.api;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api")
@Tag(name = "系統健康檢查", description = "用於監控應用程式運行狀態")
public class HealthController {

    @GetMapping("/health")
    @Operation(summary = "檢查應用程式健康狀態", description = "返回當前應用程式的健康狀態，常用於監控系統。")
    @ApiResponse(responseCode = "200", description = "健康狀態檢查成功")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(
            Map.of(
                "status", "ok",
                "service", "AidLink backend",
                "version", "v1"
            )
        );
    }
}


