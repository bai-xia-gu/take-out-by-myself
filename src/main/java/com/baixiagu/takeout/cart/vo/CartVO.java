package com.baixiagu.takeout.cart.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 购物车返回 {shopId, shopName, items, totals}
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CartVO {

    private String shopId;
    private String shopName;
    private List<CartItemVO> items;
    private int itemsTotal;
    /** 还差多少到起送价，0 表示已达标 */
    private int minOrderGap;
    /** 能否结算：营业中 + 达起送价 + 没有失效商品 */
    private boolean available;
}
