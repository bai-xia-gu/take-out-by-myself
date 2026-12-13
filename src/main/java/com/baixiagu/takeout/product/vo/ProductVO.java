package com.baixiagu.takeout.product.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 商品卡片返回对象
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductVO {

    private String productId;
    /** 菜单分组用，商品详情不填 */
    private String categoryId;
    private String name;
    private String imageUrl;
    private String description;
    private int price;
    private boolean priceFrom;
    private int monthSales;
    private String status;
    private boolean soldOut;
    private List<SpecGroupVO> specGroups;
    /** 商品详情接口额外字段 */
    private String shopName;
    private int inCartQuantity;
}
