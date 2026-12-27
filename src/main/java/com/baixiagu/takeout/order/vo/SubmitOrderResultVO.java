package com.baixiagu.takeout.order.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 提交订单返回 {orderId, status, payableAmount, expiresAt, serverTime}
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubmitOrderResultVO {

    /** 对外订单号 */
    private String orderId;
    private String status;
    private int payableAmount;
    private LocalDateTime expiresAt;
    private LocalDateTime serverTime;
}
