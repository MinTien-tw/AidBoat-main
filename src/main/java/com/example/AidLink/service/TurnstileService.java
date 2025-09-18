package com.example.AidLink.service;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import com.example.AidLink.dto.Turnstile.TurnstileResponse;

@Service
public class TurnstileService {
    // 從 application.properties 讀取設定值
    @Value("${cloudflare.turnstile.secret-key}")
    private String secretKey;

    @Value("${cloudflare.turnstile.verify-url}")
    private String verifyUrl;
    
    private final RestTemplate restTemplate = new RestTemplate();
    
    /**
     * 驗證前端傳來的 Turnstile token 是否有效
     * @param token 從前端接收到的 cf-turnstile-response token
     * @return true 驗證成功, false 失敗
     */
    public boolean verify(String token) {
        // 檢查 token 是否為空
        if (token == null || token.isEmpty()) {
            return false;
        }

        // 準備發送給 Cloudflare API 的請求體 (form-data)
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("secret", secretKey);
        body.add("response", token);
        // 如果需要，你也可以加上 remoteip 參數來增強安全性
        // body.add("remoteip", userIpAddress);

        try {
            // 發送 POST 請求
            TurnstileResponse response = restTemplate.postForObject(verifyUrl, body, TurnstileResponse.class);

            // 判斷回應結果
            if (response != null && response.success()) {
                return true;
            } else {
                return false;
            }
        } catch (Exception e) {
            return false;
        }
    }
}
