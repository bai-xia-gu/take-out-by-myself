package com.baixiagu.takeout.product.entity;

import lombok.Data;

/**
 * 规格选项，price_delta 单位分
 */
@Data
public class SpecOption {

    private Long id;
    private Long groupId;
    private String name;
    /** 加价（分） */
    private Integer priceDelta;
    private Integer sort;
}
