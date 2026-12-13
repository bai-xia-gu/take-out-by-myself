package com.baixiagu.takeout.product.dto;


import com.baixiagu.takeout.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;


@Data
@EqualsAndHashCode(callSuper = true)
public class ProductSearchQuery extends PageQuery {

    /** 必填：商品名或描述 */
    private String keyword;
}
