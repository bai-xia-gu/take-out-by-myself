package com.baixiagu.takeout.order.entity;

import lombok.Data;

/**
 * 订单明细实体，含规格快照
 */
@Data
public class OrderItem {

    private Long id;
    private Long orderId;
    private Long productId;
    private String name;
    private String imageUrl;
    private String specText;
    private String specSnapshot;
    private int unitPrice;
    private int quantity;
    private int subtotal;
}
