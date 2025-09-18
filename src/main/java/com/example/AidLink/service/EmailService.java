package com.example.AidLink.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.CompletableFuture;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    /**
     * 發送驗證碼郵件 (異步)
     * 
     * @param to               收件人郵箱
     * @param verificationCode 驗證碼
     * @return CompletableFuture<Boolean> 異步結果
     */
    @Async
    public CompletableFuture<Boolean> sendVerificationCodeAsync(String to, String verificationCode) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("AidLink - 郵箱驗證碼");
            message.setText("您的驗證碼是：" + verificationCode + "\n\n" +
                    "此驗證碼將在 10 分鐘內有效。\n" +
                    "如果這不是您的操作，請忽略此郵件。\n\n" +
                    "愛心方舟系統平台");

            mailSender.send(message);
            return CompletableFuture.completedFuture(true);
        } catch (Exception e) {
            e.printStackTrace();
            return CompletableFuture.completedFuture(false);
        }
    }

    /**
     * 發送驗證碼郵件 (同步，保留用於測試)
     * 
     * @param to               收件人郵箱
     * @param verificationCode 驗證碼
     * @return 是否發送成功
     */
    public boolean sendVerificationCode(String to, String verificationCode) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("AidLink - 帳號註冊驗證碼");
            message.setText("您的驗證碼是：" + verificationCode + "\n\n" +
                    "此驗證碼將在 10 分鐘內有效。\n" +
                    "如果這不是您的操作，請忽略此郵件。\n\n" +
                    "愛心方舟系統平台");

            mailSender.send(message);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 生成 6 位數驗證碼
     * 
     * @return 驗證碼字串
     */
    public String generateVerificationCode() {
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            code.append(random.nextInt(10));
        }
        return code.toString();
    }

    /**
     * 發送歡迎郵件
     * 
     * @param to       收件人郵箱
     * @param username 用戶名
     * @return 是否發送成功
     */
    public boolean sendWelcomeEmail(String to, String username) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("AidLink - 歡迎加入我們！");
            message.setText("親愛的 " + username + "，\n\n" +
                    "歡迎加入 AidLink！您的帳號已成功註冊。\n" +
                    "現在您可以開始使用我們的所有功能了。\n\n" +
                    "如有任何問題，請隨時聯繫我們。\n\n" +
                    "AidLink 團隊");

            mailSender.send(message);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Async
    public CompletableFuture<Boolean> sendComplete(String to, String title) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("AidLink - 分發完畢通知");
            message.setText("您於「" + title + "」捐贈的物資均已分發完畢,\n\n" +
                    "可以於您的紀錄內確認所有物資之狀況。\n" +
                    "感謝您的捐贈!\n\n" +
                    "愛心方舟系統平台");

            mailSender.send(message);
            return CompletableFuture.completedFuture(true);
        } catch (Exception e) {
            e.printStackTrace();
            return CompletableFuture.completedFuture(false);
        }
    }

    // ✅ 報名成功（正式名額）
    @Async
    public CompletableFuture<Boolean> sendEventJoinSuccess(String to, String username,
            String eventTitle, String start, String location) {
        return sendAsync(
                to,
                "AidLink - 報名成功通知",
                """
                        親愛的 %s 您好：

                        您已成功報名活動：「%s」
                        活動時間：%s
                        活動地點：%s

                        感謝您的參與！
                        AidLink 團隊
                        """.formatted(defaultName(username), eventTitle, start, defaultLoc(location)));
    }

    // ✅ 加入候補（名額滿 → 候補）
    @Async
    public CompletableFuture<Boolean> sendEventWaitlisted(String to, String username,
            String eventTitle) {
        return sendAsync(
                to,
                "AidLink - 候補通知",
                """
                        親愛的 %s 您好：

                        您已加入活動「%s」的候補名單。
                        若有名額釋出，我們會再以郵件通知您。

                        AidLink 團隊
                        """.formatted(defaultName(username), eventTitle));
    }

    // ✅ 遞補成功（有人取消 → 候補轉正式）
    @Async
    public CompletableFuture<Boolean> sendEventPromoted(String to, String username,
            String eventTitle, String start, String location) {
        return sendAsync(
                to,
                "AidLink - 候補遞補成功",
                """
                        親愛的 %s 您好：

                        恭喜您！您已遞補為活動「%s」的正式名額。
                        活動時間：%s
                        活動地點：%s

                        期待您的到來！
                        AidLink 團隊
                        """.formatted(defaultName(username), eventTitle, start, defaultLoc(location)));
    }

    /* ========== 共用底層（你已經有類似方法，這裡統一一下） ========== */
    @Async
    public CompletableFuture<Boolean> sendAsync(String to, String subject, String body) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(to);
            msg.setSubject(subject);
            msg.setText(body);
            mailSender.send(msg);
            return CompletableFuture.completedFuture(true);
        } catch (Exception e) {
            e.printStackTrace();
            return CompletableFuture.completedFuture(false);
        }
    }

    private String defaultName(String name) {
        return (name == null || name.isBlank()) ? "用戶" : name;
    }

    private String defaultLoc(String loc) {
        return (loc == null || loc.isBlank()) ? "（未提供地點）" : loc;
    }

}
