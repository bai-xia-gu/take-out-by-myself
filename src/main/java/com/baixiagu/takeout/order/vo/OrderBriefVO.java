package com.baixiagu.takeout.order.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单列表项
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderBriefVO {

    private String orderId;
    private String shopId;
    private String shopName;
    private String status;
    private String statusText;
    private List<OrderItemBriefVO> itemsBrief;
    private int itemCount;
    private int payableAmount;
    private RefundBriefVO refund;
    private boolean reviewed;
    private List<String> actions;
    private LocalDateTime createdAt;
}
