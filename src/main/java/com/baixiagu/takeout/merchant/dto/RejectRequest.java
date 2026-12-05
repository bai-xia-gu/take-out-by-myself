package com.baixiagu.takeout.merchant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RejectRequest {

    @NotBlank(message = "拒绝原因不能为空")
    @Size(max = 50, message = "拒绝原因最多50个字符")
    private String reason;
}
