package com.baixiagu.takeout.refund.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 申请退款入参 {reason, description, images}
 */
@Data
public class ApplyRefundParams {

    @NotBlank(message = "退款原因不能为空")
    @Size(max = 64, message = "退款原因过长")
    private String reason;

    @Size(max = 100, message = "补充说明最多 100 字")
    private String description;

    @Size(max = 3, message = "凭证图最多 3 张")
    private List<String> images;
}
