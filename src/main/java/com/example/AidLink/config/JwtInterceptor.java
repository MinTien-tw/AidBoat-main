package com.example.AidLink.config;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.example.AidLink.service.TokenBlacklistService;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
@SuppressWarnings("null")
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private TokenBlacklistService tokenBlacklistService;

    // 發送錯誤回應
    private static void sendErrorResponse(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String errorJson = String.format("{\"error\": \"%s\", \"status\": %d}", message, status);
        response.getWriter().write(errorJson);
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        // 獲取請求路徑
        String requestURI = request.getRequestURI();
        // 檢查請求頭是否包含 Authorization
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            sendErrorResponse(response, 401, "未提供有效的JWT token");
            return false;
        }

        try {
            // 獲取JWT token， 並移除"Bearer "前綴
            String token = authHeader.substring(7);

            // 檢查 token 是否在黑名單中
            if (tokenBlacklistService.isTokenBlacklisted(token)) {
                sendErrorResponse(response, 401, "此 token 已經被登出，請重新登入");
                return false;
            }

            // 驗證JWT token並獲取Claims
            Claims claims = jwtUtil.validateTokenAndGetClaims(token);

            // 獲取角色和帳號
            String role = claims.get("role", String.class);
            String account = claims.getSubject();
            String id = claims.get("id", String.class);

            // 檢查角色是否符合路徑要求
            if (requestURI.startsWith("/admin/")) {
                if (!role.equals("ADMIN") && !role.equals("CHARITY")) {
                    sendErrorResponse(response, 403, "權限不足，需要後台管理員權限");
                    return false;
                }
                if (requestURI.contains("/review")) {
                    if (!role.equals("ADMIN")) {
                        sendErrorResponse(response, 403, "此功能僅限管理員使用");
                        return false;
                    }
                }
            } else if (requestURI.startsWith("/user/")) {
                if (!role.equals("USER")) {
                    sendErrorResponse(response, 403, "請先登入會員，才能繼續操作");
                    return false;
                }
            } else if (requestURI.startsWith("/charity/")) {
                if (!role.equals("CHARITY")) {
                    sendErrorResponse(response, 403, "權限不足，需要慈善機構權限");
                    return false;
                }
            }

            // 將帳號和角色設置到request中
            request.setAttribute("account", account);
            request.setAttribute("role", role);
            request.setAttribute("id", id);

            return true;
        } catch (Exception e) {
            sendErrorResponse(response, 401, "無效的JWT token");
            return false;
        }
    }
}
