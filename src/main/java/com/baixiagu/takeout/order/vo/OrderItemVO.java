package com.baixiagu.takeout.order.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 订单明细返回对象
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class OrderItemVO {

    private String productId;
    private String name;
    private String imageUrl;
    /** 如「大份,微辣」；无规格为空串 */
    private String specText;
    private int unitPrice;
    private int quantity;
    private int subtotal;
}
