package com.baixiagu.takeout.cart.entity;

import lombok.Data;

/**
 * 购物车条目实体
 */
@Data
public class CartItem {

    private Long id;
    private Long userId;
    private Long shopId;
    private Long productId;
    private String specKey;
    private String specSnapshot;
    private Integer unitPrice;
    private Integer quantity;
}
