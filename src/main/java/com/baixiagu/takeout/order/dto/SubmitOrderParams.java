package com.baixiagu.takeout.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 提交订单入参，含 requestId 幂等键
 */
@Data
public class SubmitOrderParams {

    @NotBlank(message = "requestId 不能为空")
    @Size(max = 64, message = "requestId 过长")
    private String requestId;

    @NotBlank(message = "addressId 不能为空")
    private String addressId;

    /** user_coupon.id，可为空 */
    private String couponId;

    /** 最多 50 字，超长在 Service 里返回 40003 */
    private String remark;
}
