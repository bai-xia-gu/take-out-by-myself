package com.baixiagu.takeout.merchant.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminRefundVO {

    private String refundId;
    /** 对外订单号 */
    private String orderId;
    private String userNickname;
    private String receiverPhone;
    private int amount;
    private String reason;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime handledAt;
}
