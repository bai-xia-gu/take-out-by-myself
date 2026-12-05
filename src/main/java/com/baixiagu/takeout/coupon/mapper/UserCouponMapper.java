package com.baixiagu.takeout.coupon.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * user_coupon 表
 */
@Mapper
public interface UserCouponMapper {

    int restore(@Param("id") Long id);

 }
