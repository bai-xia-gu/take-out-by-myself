package com.baixiagu.takeout.refund.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 退款单实体
 */
@Data
public class Refund {

    private Long id;
    private Long orderId;
    private Long userId;
    private Long shopId;
    private Integer amount;
    private String reason;
    private String description;
    private String images;
    /** PENDING_REVIEW / REFUNDED / REJECTED */
    private String status;
    private String rejectReason;
    private LocalDateTime createdAt;
    private LocalDateTime handledAt;
}
