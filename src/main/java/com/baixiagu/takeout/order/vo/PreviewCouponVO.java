package com.baixiagu.takeout.order.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 预览中的可用券
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreviewCouponVO {

    /** user_coupon.id */
    private String couponId;
    private String name;
    private int amount;
    private int threshold;
    private boolean available;
    private String unavailableReason;
}
