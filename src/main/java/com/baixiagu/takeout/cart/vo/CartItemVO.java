package com.baixiagu.takeout.cart.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 购物车条目返回对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartItemVO {

    private String cartItemId;
    private String productId;
    private String name;
    private String imageUrl;
    /** 由 spec_snapshot 拼出来，如「微辣+加藕片」 */
    private String specText;
    private int unitPrice;
    private int quantity;
    private int subtotal;
    /** 下架 / 售罄 / 已删除 */
    private boolean invalid;
}
