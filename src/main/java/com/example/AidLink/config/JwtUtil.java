package com.example.AidLink.config;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

    // 使用配置文件中的密鑰
    @Value("${jwt.secret}")
    private String secretKeyString;

    // 使用固定的密鑰，避免重啟後失效
    // private final SecretKey SECRET_KEY = Keys.secretKeyFor(SignatureAlgorithm.HS256);
    
    @Value("${jwt.expiration}")
    private long expirationTime;

    // 使用配置文件中的密鑰
    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(secretKeyString.getBytes());
    }

    // 產生JWT token
    public String generateToken(String account, String role, String id) {
        return Jwts.builder()
                .setSubject(account)
                .claim("role", role)
                .claim("id", id)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(getSecretKey())
                .compact();
    }

    // 產生刷新 token（較長有效期）
    public String generateRefreshToken(String account, String role, String id) {
        return Jwts.builder()
                .setSubject(account)
                .claim("role", role)
                .claim("type", "refresh")
                .claim("id", id)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationTime * 7)) // 7倍有效期
                .signWith(getSecretKey())
                .compact();
    }

    // 檢查是否為刷新 token
    public boolean isRefreshToken(String token) {
        try {
            Claims claims = validateTokenAndGetClaims(token);
            String type = claims.get("type", String.class);
            return "refresh".equals(type);
        } catch (Exception e) {
            return false;
        }
    }

    // 驗證JWT token
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(getSecretKey()).build().parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // 驗證JWT token並獲取Claims
    public Claims validateTokenAndGetClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSecretKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // 獲取JWT token中的帳號
    public String getUsername(String token) {
        return validateTokenAndGetClaims(token).getSubject();
    }

    // 獲取JWT token中的角色
    public String getRole(String token) {
        return validateTokenAndGetClaims(token).get("role", String.class);
    }

    // 獲取JWT token中的 id
    public String getId(String token) {
        return validateTokenAndGetClaims(token).get("id", String.class);
    }
}
