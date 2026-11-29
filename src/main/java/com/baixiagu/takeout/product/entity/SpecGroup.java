package com.baixiagu.takeout.product.entity;

import lombok.Data;

/**
 * 规格组（辣度、份量）
 */
@Data
public class SpecGroup {


    private Long id;
    private Long productId;
    private String name;
    /** SINGLE / MULTI */
    private String type;
    /** 1 = 必选 */
    private Integer required;
    private Integer sort;
}
