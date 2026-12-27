package com.baixiagu.takeout.coupon.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 券包联表查询结果
 */
@Data
public class UserCouponRow {

    private Long userCouponId;
    private Long couponId;
    private Long shopId;
    private String name;
    private int amount;
    private int threshold; // 订单金额阈值
    private String status;
    private LocalDateTime expireAt;
}
