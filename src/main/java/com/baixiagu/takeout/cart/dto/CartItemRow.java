package com.baixiagu.takeout.cart.dto;

import lombok.Data;

/**
 * 购物车联表查询结果
 */
@Data
public class CartItemRow {

    private Long cartItemId;
    private Long shopId;
    private String shopName;
    private int minOrderAmount;
    private String businessStatus;
    private Long productId;
    private String name;
    private String imageUrl;
    private int unitPrice; // 单价
    private int quantity;
    private String specSnapshot;
    private String productStatus;
    private int soldOut;
    private int productDeleted;
}
