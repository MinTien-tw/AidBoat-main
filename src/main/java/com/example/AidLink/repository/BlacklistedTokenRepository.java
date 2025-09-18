package com.example.AidLink.repository;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.AidLink.entity.BlacklistedToken;

public interface BlacklistedTokenRepository extends JpaRepository<BlacklistedToken, Long> {
    
    // 檢查 token 是否在黑名單中
    boolean existsByToken(String token);
    
    // 刪除過期的 token，過期時間小於現在時間，即過期
    @Modifying
    @Query("DELETE FROM BlacklistedToken b WHERE b.expiredAt < :now")
    int deleteExpiredTokens(@Param("now") LocalDateTime now);

    // 計算黑名單中的 token 數量
    @Query("SELECT COUNT(b) FROM BlacklistedToken b")
    long countBlacklistedTokens(@Param("account") String account);
}
