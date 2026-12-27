package com.baixiagu.takeout.order.dto;

import lombok.Data;

/**
 * 订单列表商品缩略查询结果
 */
@Data
public class OrderItemBriefRow {

    private Long orderPk;
    private String name;
    private String imageUrl;
    private int quantity;
}
