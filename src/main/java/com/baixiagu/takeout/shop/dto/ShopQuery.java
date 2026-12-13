package com.baixiagu.takeout.shop.dto;

import com.baixiagu.takeout.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;


@Data
@EqualsAndHashCode(callSuper = true)
public class ShopQuery extends PageQuery {

    private String keyword;
    private String categoryId;
    /** DEFAULT / RATING / SALES */
    private String sort;
}
