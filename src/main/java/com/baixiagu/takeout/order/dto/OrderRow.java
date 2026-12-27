package com.baixiagu.takeout.order.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 订单列表联表查询结果
 */
@Data
public class OrderRow {

    private Long orderPk; // 订单主键
    private String orderId;
    private Long shopId;
    private String shopName;
    private String status;
    private int payableAmount;
    private int refundedAmount;
    private LocalDateTime createdAt;
    private Long refundId;
    private String refundStatus;
    private Integer refundAmount;
    private int reviewedCount;
}
