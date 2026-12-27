package com.baixiagu.takeout.order.dto;

import com.baixiagu.takeout.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 订单列表查询
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OrderQuery extends PageQuery {

    /** ALL / TO_REVIEW / AFTER_SALE */
    private String tab;
}
