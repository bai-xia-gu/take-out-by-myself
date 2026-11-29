package com.baixiagu.takeout.product.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 规格选项返回对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SpecOptionVO {

    private String optionId;
    private String name;
    /** 加价（分） */
    private int priceDelta;
}
