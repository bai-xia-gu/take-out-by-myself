package com.baixiagu.takeout.order.dto;

import lombok.Data;

/**
 * 订单预览入参
 */
@Data
public class PreviewOrderParams {

    /** 不传取默认地址 */
    private String addressId;

    /** 预选的券，传的是 user_coupon.id */
    private String couponId;
}
