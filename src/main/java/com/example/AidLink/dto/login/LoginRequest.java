package com.example.AidLink.dto.login;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class LoginRequest {

    @NotEmpty(message = "帳號不能為空")
    private String account;
    @NotEmpty(message = "密碼不能為空")
    private String password;
    private String role;
}
