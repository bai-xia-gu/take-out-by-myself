package com.baixiagu.takeout.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录入参 {code}
 */
@Data
public class LoginRequest {

    @NotBlank(message = "code 不能为空")
    private String code;
}
