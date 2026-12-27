package com.baixiagu.takeout.order.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 订单列表商品缩略
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemBriefVO {

    private String name;
    private String imageUrl;
    private int quantity;
}
