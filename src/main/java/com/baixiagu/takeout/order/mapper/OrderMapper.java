package com.baixiagu.takeout.order.mapper;

import com.baixiagu.takeout.merchant.vo.AdminOrderVO;
import com.baixiagu.takeout.order.dto.OrderRow;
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

    Order selectByRequestId(@Param("requestId") String requestId);

    int insert(Order order);

    List<OrderRow> selectUserPage(@Param("userId") Long userId,
                                  @Param("tab") String tab);

    int pay(@Param("orderId") Long orderId,
            @Param("userId") Long userId);

    int cancelUnpaid(@Param("orderId") Long orderId,
                     @Param("userId") Long userId,
                     @Param("reason") String reason);

    int cancelPaid(@Param("orderId") Long orderId,
                   @Param("userId") Long userId,
                   @Param("reason") String reason);
}
