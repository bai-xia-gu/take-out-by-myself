package com.baixiagu.takeout.order.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 订单实体
 */
@Data
public class Order {

    /** 内部自增主键，只用于关联 order_item / refund */
    private Long id;
    /** 对外订单号 */
    private String orderNo;
    private Long userId;
    private Long shopId;
    private String status;
    private Integer itemsTotal;
    private Integer deliveryFee;
    private Long userCouponId;
    private String couponName;
    private Integer discountAmount;
    private Integer payableAmount;
    private Integer refundedAmount;
    private String receiverName;
    private String receiverPhone;
    private String receiverDetail;
    private String remark;
    private String requestId;
    private String cancelReason;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
    private LocalDateTime expiresAt;
    private LocalDateTime completedAt;
    private LocalDateTime cancelledAt;
}
