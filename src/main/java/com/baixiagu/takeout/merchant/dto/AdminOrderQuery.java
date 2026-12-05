package com.baixiagu.takeout.merchant.dto;

import com.baixiagu.takeout.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;


@Data
@EqualsAndHashCode(callSuper = true)
public class AdminOrderQuery extends PageQuery {
    /** ALL / PENDING_ACCEPT / PREPARING / DELIVERING / COMPLETED / AFTER_SALE */
    private String tab;

    /** 订单号精确 或 收货手机号模糊 */
    private String keyword;
}
