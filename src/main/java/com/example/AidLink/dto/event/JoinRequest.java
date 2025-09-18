package com.example.AidLink.dto.event;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class JoinRequest {

    @NotNull(message = "活動ID不能為空")
    private Integer eventId;

    @NotBlank(message = "姓名不能為空")
    private String name;

    @Email(message = "Email 格式不正確")
    private String email;

    @NotBlank(message = "電話不能為空")
    private String phone;

    private String address;

    @Size(max = 200, message = "備註不能超過200字")
    private String note;

    private Boolean waitlist = false; // 是否候補，預設 false
}
