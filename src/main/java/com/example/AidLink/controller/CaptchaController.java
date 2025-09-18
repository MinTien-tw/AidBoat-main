package com.example.AidLink.controller;

import com.example.AidLink.service.CaptchaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/captcha")
public class CaptchaController {

    @Autowired
    private CaptchaService captchaService;

    // 生成驗證碼
    @PostMapping("/generate")
    public ResponseEntity<?> generateCaptcha(@RequestBody(required = false) Map<String, String> request) {
        String sessionId = (request != null && request.containsKey("sessionId") && request.get("sessionId") != null) 
                            ? request.get("sessionId") 
                            : captchaService.generateSessionId();
        
        try {
            String captchaImage = captchaService.generateCaptchaImage(sessionId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("captchaImage", captchaImage);
            response.put("sessionId", sessionId);
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "生成驗證碼失敗"));
        }
    }

    // 刷新驗證碼
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshCaptcha(@RequestBody Map<String, String> request) {
        String sessionId = request.get("sessionId");
        if (sessionId == null || sessionId.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "SessionId 不可為空"));
        }

        try {
            String captchaImage = captchaService.generateCaptchaImage(sessionId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("captchaImage", captchaImage);
            response.put("sessionId", sessionId);
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "刷新驗證碼失敗"));
        }
    }

    // 驗證驗證碼
    @PostMapping("/verify")
    public ResponseEntity<?> verifyCaptcha(@RequestBody Map<String, String> request) {
        String sessionId = request.get("sessionId");
        String captcha = request.get("captcha");

        if (sessionId == null || sessionId.isEmpty() || captcha == null || captcha.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "valid", false, "message", "參數不可為空"));
        }

        boolean isValid = captchaService.verifyCaptcha(sessionId, captcha);
        return ResponseEntity.ok(Map.of("success", true, "valid", isValid, "message", isValid ? "驗證碼正確" : "驗證碼錯誤"));
    }
}
