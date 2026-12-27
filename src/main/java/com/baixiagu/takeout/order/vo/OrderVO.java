package com.baixiagu.takeout.order.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单详情
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderVO {

    private String orderId;
    private String shopId;
    private String shopName;
    private String status;
    private String statusText;
    private List<OrderItemVO> items;
    private int itemsTotal;
    private int deliveryFee;
    private String couponId;
    private String couponName;
    private int discountAmount;
    private int payableAmount;
    private int refundedAmount;
    private OrderAddressVO address;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
    private LocalDateTime expiresAt;
    private LocalDateTime serverTime;
    private String cancelReason;
    private List<TimelineNodeVO> timeline;
    private RefundBriefVO refund;
    private boolean reviewed;
    private List<String> actions;
}
