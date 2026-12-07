package com.baixiagu.takeout.order.mapper;

import com.baixiagu.takeout.merchant.vo.AdminOrderVO;
import com.baixiagu.takeout.order.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * orders 表
 */
@Mapper
public interface OrderMapper {

    List<AdminOrderVO> selectAdminPage(@Param("shopId") Long shopId,
                                       @Param("tab") String tab,
                                       @Param("keyword") String keyword);

    Order selectByOrderNo(@Param("orderNo") String orderNo);

    int updateStatus(@Param("orderId") Long orderId,
                     @Param("shopId") Long shopId,
                     @Param("from") String from,
                     @Param("to") String to);

    int cancelByReject(@Param("orderId") Long orderId,
                       @Param("shopId") Long shopId,
                       @Param("reason") String reason);

    Order selectById(@Param("orderId") Long orderId);

    void addRefundedAmount(@Param("orderId") Long orderId,
                           @Param("amount") Integer amount);
}
