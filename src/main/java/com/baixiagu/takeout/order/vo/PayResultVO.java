package com.baixiagu.takeout.order.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 支付返回 {orderId, status, statusText, paidAt}
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayResultVO {

    private String orderId;
    private String status;
    private String statusText;
    private LocalDateTime paidAt;
}
