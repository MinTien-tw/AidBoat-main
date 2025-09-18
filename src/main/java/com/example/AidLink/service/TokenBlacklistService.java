package com.example.AidLink.service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.example.AidLink.config.JwtUtil;
import com.example.AidLink.entity.BlacklistedToken;
import com.example.AidLink.repository.BlacklistedTokenRepository;

import io.jsonwebtoken.Claims;

@Service
public class TokenBlacklistService {

    @Autowired
    private BlacklistedTokenRepository blacklistedTokenRepository;

    @Autowired
    private JwtUtil jwtUtil;

    // 將 token 加入黑名單
    public void addToBlacklist(String token) {
        try {
            // 驗證 token 並取得到期時間和帳號
            Claims claims = jwtUtil.validateTokenAndGetClaims(token);
            Date expiry = claims.getExpiration();
            String account = claims.getSubject();
            String userId = claims.get("id", String.class);

            // 轉換到期時間
            LocalDateTime expiredAt = expiry.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
            LocalDateTime createdAt = LocalDateTime.now();

            // 建立黑名單實體
            BlacklistedToken blacklistedToken = new BlacklistedToken();
            blacklistedToken.setToken(token);
            blacklistedToken.setAccount(account);
            blacklistedToken.setUserId(UUID.fromString(userId));
            blacklistedToken.setExpiredAt(expiredAt);
            blacklistedToken.setCreatedAt(createdAt);

            blacklistedTokenRepository.save(blacklistedToken);
        } catch (Exception e) {
            // 如果驗證失敗，仍然將 token 加入黑名單，但不遞迴呼叫
            LocalDateTime createdAt = LocalDateTime.now();
            LocalDateTime expiredAt = createdAt.plusDays(1); // 設定預設過期時間為1天後
            
            BlacklistedToken blacklistedToken = new BlacklistedToken();
            blacklistedToken.setToken(token);
            blacklistedToken.setAccount("unknown"); // 無法解析帳號時設為 unknown
            blacklistedToken.setExpiredAt(expiredAt);
            blacklistedToken.setCreatedAt(createdAt);

            blacklistedTokenRepository.save(blacklistedToken);
        }
    }

    // 檢查 token 是否在黑名單中
    public boolean isTokenBlacklisted(String token) {
        return blacklistedTokenRepository.existsByToken(token);
    }
    
    // 定時刪除過期 token
    @Scheduled(fixedRate = 60000)
    public void cleanupExpiredTokens() {
        try{
            LocalDateTime now = LocalDateTime.now();
            int deletedCount = blacklistedTokenRepository.deleteExpiredTokens(now);
            System.out.println("刪除過期 token 數量: " + deletedCount);
        } catch (Exception e) {
            System.err.println("刪除過期 token 時發生錯誤: " + e.getMessage());
        }
    }
}

