package com.example.AidLink.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.AidLink.config.JwtUtil;
import com.example.AidLink.dto.MessageDTO;
import com.example.AidLink.dto.login.LoginRequest;
import com.example.AidLink.entity.Users;
import com.example.AidLink.service.AuthService;
import com.example.AidLink.service.TokenBlacklistService;
import com.example.AidLink.service.UsersService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UsersService usersService;

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private TokenBlacklistService tokenBlacklistService;
    
    // 登入
    @PostMapping("/login")
    public MessageDTO login(@RequestBody LoginRequest request) {
        MessageDTO messageDTO = new MessageDTO();
        // 檢查帳號密碼
        Users user = usersService.checkLogin(request.getAccount(), request.getPassword());

        try {
            if (user != null) {
                // 檢查身分
                String actualRole = user.getRole();
                // 檢查請求的身分
                String requestedRole = request.getRole();
                
                // 角色權限檢查邏輯
                boolean roleAllowed = false;
                
                if ("USER".equals(requestedRole)) {
                    // USER 角色：只有 USER 帳號可以登入
                    roleAllowed = "USER".equals(actualRole);
                } else if ("CHARITY".equals(requestedRole)) {
                    // CHARITY 角色：CHARITY 和 ADMIN 帳號都可以登入
                    roleAllowed = "CHARITY".equals(actualRole) || "ADMIN".equals(actualRole);
                } else if ("ADMIN".equals(requestedRole)) {
                    // ADMIN 角色：只有 ADMIN 帳號可以登入
                    roleAllowed = "ADMIN".equals(actualRole);
                }
                
                // 檢查身分是否符合
                if (!roleAllowed) {
                    messageDTO.setSuccess(false);
                    messageDTO.setMessage("身分或帳號密碼不符");
                    messageDTO.setData(null);
                    return messageDTO;
                }

                // 生成 token
                String token = jwtUtil.generateToken(request.getAccount(), request.getRole(), user.getId().toString());
                
                // 回傳 token
                Map<String, Object> response = new HashMap<>();
                response.put("token", token);
                response.put("role", user.getRole());  // 回傳實際角色，不是請求的角色
                response.put("account", user.getAccount());
                response.put("id", user.getId().toString());

                messageDTO.setSuccess(true);
                messageDTO.setMessage("登入成功");
                messageDTO.setData(response);
            } else {
                messageDTO.setSuccess(false);
                messageDTO.setMessage("帳號或密碼錯誤");
                messageDTO.setData(null);
            }
        } catch (Exception e) {
            messageDTO.setSuccess(false);
            messageDTO.setMessage("登入失敗");
            messageDTO.setData(null);
        }
        return messageDTO;
    }

    // 登出
    @PostMapping("/logout")
    public MessageDTO logout(HttpServletRequest request) {
        
        MessageDTO messageDTO = new MessageDTO();

        try {
            // 獲取 token
            String authHeader = request.getHeader("Authorization");
            
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);

                // 將 token 加入黑名單
                tokenBlacklistService.addToBlacklist(token);

                messageDTO.setSuccess(true);
                messageDTO.setMessage("登出成功");
                messageDTO.setData(null);
            } else {
                messageDTO.setSuccess(false);
                messageDTO.setMessage("未提供有效的 token");
                messageDTO.setData(null);
            }
        } catch (Exception e) {
            messageDTO.setSuccess(false);
            messageDTO.setMessage("登出失敗");
            messageDTO.setData(null);
        }
        return messageDTO;
    }

    // 一般民眾註冊
    @PostMapping("/register")
    public MessageDTO register(@RequestBody Map<String, Object> request) {
        MessageDTO messageDTO = new MessageDTO();
        try {
            // 從 Map 中提取數據
            String account = (String) request.get("account");
            String password = (String) request.get("password");
            
            @SuppressWarnings("unchecked")
            Map<String, Object> usersDetail = (Map<String, Object>) request.get("usersDetail");
            
            String fullname = (String) usersDetail.get("fullname");
            String email = (String) usersDetail.get("email");
            String phone = (String) usersDetail.get("phone");
            
            // 驗證數據
            if (account == null || password == null || fullname == null || email == null || phone == null) {
                messageDTO.setSuccess(false);
                messageDTO.setMessage("註冊失敗：必填欄位不能為空");
                messageDTO.setData(null);
                return messageDTO;
            }
        
            
            // 註冊
            Users users = authService.registerUser(account, password, fullname, email, phone);
            messageDTO.setSuccess(true);
            messageDTO.setMessage("註冊成功");
            messageDTO.setData(users);
            
        } catch (Exception e) {
            System.out.println("註冊失敗，錯誤訊息: " + e.getMessage());
            e.printStackTrace();
            messageDTO.setSuccess(false);
            messageDTO.setMessage("註冊失敗: " + e.getMessage());
            messageDTO.setData(null);
        }
        return messageDTO;
    }

    // 慈善團體註冊
    @PostMapping("/charity-register")
    public MessageDTO charityRegister(@RequestBody Map<String, Object> request) {
        MessageDTO messageDTO = new MessageDTO();
        try {
            // 從 Map 中提取數據
            String account = (String) request.get("account");
            String password = (String) request.get("password");

            @SuppressWarnings("unchecked")
            Map<String, Object> usersDetail = (Map<String, Object>) request.get("usersDetail");
            
            String address = (String) usersDetail.get("address");
            String biotext = (String) usersDetail.get("biotext");
            String email = (String) usersDetail.get("email");
            String filePath = (String) usersDetail.get("filePath");
            String fullname = (String) usersDetail.get("fullname");
            String groupname = (String) usersDetail.get("groupname");
            String userNo = (String) usersDetail.get("userNo");
            String phone = (String) usersDetail.get("phone");
            byte[] picture = (byte[]) usersDetail.get("picture");

            // 註冊
            Users users = authService.registerCharity(account, password, fullname, email, userNo, phone, address, biotext, filePath, picture, groupname);
            messageDTO.setSuccess(true);
            messageDTO.setMessage("註冊成功");
            messageDTO.setData(users);
        } catch (Exception e) {
            System.out.println("註冊失敗，錯誤訊息: " + e.getMessage());
            e.printStackTrace();
            messageDTO.setSuccess(false);
            messageDTO.setMessage("註冊失敗: " + e.getMessage());
            messageDTO.setData(null);
        }
        return messageDTO;
    }
    
}
