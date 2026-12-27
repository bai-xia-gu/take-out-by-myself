package com.baixiagu.takeout.coupon.mapper;

import com.baixiagu.takeout.coupon.dto.UserCouponRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * user_coupon 表
 */
@Mapper
public interface UserCouponMapper {

    int restore(@Param("id") Long id);

    List<UserCouponRow> selectByUserAndShop(@Param("userId") Long userId,
                                            @Param("shopId") Long shopId);

    UserCouponRow selectUsableById(@Param("id") Long id,
                                   @Param("userId") Long userId,
                                   @Param("shopId") Long shopId);

    int markUsed(@Param("userCouponId") Long userCouponId,
                 @Param("userId") Long userId,
                 @Param("orderId") Long orderId);
}
