package com.baixiagu.takeout.order.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 订单状态流水实体
 */
@Data
public class OrderStatusLog {

    private Long id;
    private Long orderId;
    private String status;
    private String statusText;
    private LocalDateTime createdAt;
}
