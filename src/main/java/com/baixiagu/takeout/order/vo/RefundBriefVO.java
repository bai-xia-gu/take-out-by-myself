package com.baixiagu.takeout.order.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 订单详情里的退款摘要
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefundBriefVO {

    private String refundId;
    private int amount;
    private String status;
    private String reason;
    private LocalDateTime createdAt;
    private LocalDateTime handledAt;
}
