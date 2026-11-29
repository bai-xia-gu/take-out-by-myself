package com.baixiagu.takeout.product.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 商品实体
 */
@Data
public class Product {

    private Long id;
    private Long shopId;
    private Long categoryId;
    private String name;
    private String imageUrl;
    private String description;
    private Integer price;
    /** 1 = 有规格组，前端显示「起」 */
    private Integer priceFrom;
    private Integer monthSales;
    /** ON_SALE / OFF_SHELF */
    private String status;
    private Integer soldOut;
    private Integer sort;
    private Integer deleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
