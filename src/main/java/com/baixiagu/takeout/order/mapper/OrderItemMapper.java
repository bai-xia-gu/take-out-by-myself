package com.baixiagu.takeout.order.mapper;

import com.baixiagu.takeout.order.dto.OrderItemBriefRow;
import com.baixiagu.takeout.order.entity.OrderItem;
import com.baixiagu.takeout.order.vo.OrderItemVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/**
 * order_item 表
 */
@Mapper
public interface OrderItemMapper {

    /**
     * 根据订单ID查询订单商品
     * @param orderId 订单ID
     * @return 订单商品列表
     */
    List<OrderItemVO> selectByOrderId(@Param("orderId") Long orderId);

    int insert(OrderItem item);

    List<OrderItemBriefRow> selectBriefByOrderIds(@Param("orderIds") List<Long> orderIds);
}
