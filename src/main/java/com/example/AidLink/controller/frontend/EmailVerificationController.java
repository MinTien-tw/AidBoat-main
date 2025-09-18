package com.example.AidLink.controller.frontend;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.AidLink.service.EmailService;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/email")
//@CrossOrigin(origins = "*")
public class EmailVerificationController {

    @Autowired
    private EmailService emailService;
    
    // 使用 ConcurrentHashMap 儲存驗證碼和過期時間
    private final ConcurrentHashMap<String, String> verificationCodes = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Long> codeExpiryTimes = new ConcurrentHashMap<>();

    /**
     * 發送驗證碼
     */
    @PostMapping("/send-code")
    public ResponseEntity<Map<String, Object>> sendVerificationCode(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        
        if (email == null || email.trim().isEmpty()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "郵箱地址不能為空");
            return ResponseEntity.badRequest().body(response);
        }

        try {
            // 生成驗證碼
            String verificationCode = emailService.generateVerificationCode();
            
            // 儲存驗證碼和過期時間（10分鐘後過期）
            verificationCodes.put(email, verificationCode);
            codeExpiryTimes.put(email, System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(10));
            
            // 同步發送郵件
            boolean sent = emailService.sendVerificationCode(email, verificationCode);
            
            if (sent) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "驗證碼已發送到您的郵箱");
                return ResponseEntity.ok(response);
            } else {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "郵件發送失敗，請稍後再試");
                return ResponseEntity.internalServerError().body(response);
            }
            
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "發送驗證碼時發生錯誤：" + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * 驗證驗證碼
     */
    @PostMapping("/verify-code")
    public ResponseEntity<Map<String, Object>> verifyCode(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String code = request.get("code");
        
        if (email == null || code == null) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "郵箱和驗證碼不能為空");
            return ResponseEntity.badRequest().body(response);
        }

        // 檢查驗證碼是否存在且未過期
        String storedCode = verificationCodes.get(email);
        Long expiryTime = codeExpiryTimes.get(email);
        
        if (storedCode == null || expiryTime == null) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "驗證碼不存在或已過期");
            return ResponseEntity.badRequest().body(response);
        }

        // 檢查是否過期
        if (System.currentTimeMillis() > expiryTime) {
            // 清理過期的驗證碼
            verificationCodes.remove(email);
            codeExpiryTimes.remove(email);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "驗證碼已過期");
            return ResponseEntity.badRequest().body(response);
        }

        // 驗證碼比對
        if (storedCode.equals(code)) {
            // 驗證成功，刪除驗證碼
            verificationCodes.remove(email);
            codeExpiryTimes.remove(email);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "驗證碼驗證成功");
            return ResponseEntity.ok(response);
        } else {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "驗證碼不正確");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 檢查郵箱是否已發送過驗證碼
     */
    @GetMapping("/check-code-status/{email}")
    public ResponseEntity<Map<String, Object>> checkCodeStatus(@PathVariable String email) {
        String storedCode = verificationCodes.get(email);
        Long expiryTime = codeExpiryTimes.get(email);
        
        Map<String, Object> response = new HashMap<>();
        
        if (storedCode != null && expiryTime != null) {
            // 檢查是否過期
            if (System.currentTimeMillis() <= expiryTime) {
                long remainingSeconds = TimeUnit.MILLISECONDS.toSeconds(expiryTime - System.currentTimeMillis());
                response.put("hasCode", true);
                response.put("remainingSeconds", remainingSeconds);
            } else {
                // 清理過期的驗證碼
                verificationCodes.remove(email);
                codeExpiryTimes.remove(email);
                response.put("hasCode", false);
            }
        } else {
            response.put("hasCode", false);
        }
        
        response.put("success", true);
        return ResponseEntity.ok(response);
    }
}
