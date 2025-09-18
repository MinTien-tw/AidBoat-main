package com.example.AidLink.service;

import com.google.code.kaptcha.impl.DefaultKaptcha;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CaptchaService {
    
    @Autowired
    private DefaultKaptcha defaultKaptcha;
    
    // 使用記憶體存儲驗證碼，簡單方便
    private static final ConcurrentHashMap<String, String> captchaStore = new ConcurrentHashMap<>();
    
    // 生成驗證碼圖片
    public String generateCaptchaImage(String sessionId) throws IOException {
        String captchaText = defaultKaptcha.createText();
        BufferedImage captchaImage = defaultKaptcha.createImage(captchaText);
        
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ImageIO.write(captchaImage, "png", outputStream);
        byte[] imageBytes = outputStream.toByteArray();
        String base64Image = Base64.getEncoder().encodeToString(imageBytes);
        
        // 存儲驗證碼到記憶體
        captchaStore.put(sessionId, captchaText);
        
        return "data:image/png;base64," + base64Image;
    }
    
    // 驗證驗證碼
    public boolean verifyCaptcha(String sessionId, String inputCaptcha) {
        if (sessionId == null || inputCaptcha == null) {
            return false;
        }
        
        String storedCaptcha = captchaStore.get(sessionId);
        
        if (storedCaptcha == null) {
            return false;
        }
        
        boolean isValid = storedCaptcha.equalsIgnoreCase(inputCaptcha.trim());
        
        if (isValid) {
            captchaStore.remove(sessionId); // 驗證成功後刪除
        }
        
        return isValid;
    }
    
    // 生成會話ID
    public String generateSessionId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
