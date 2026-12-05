package com.baixiagu.takeout.order.mapper;

import com.baixiagu.takeout.order.entity.OrderStatusLog;
import com.baixiagu.takeout.order.vo.OrderItemVO;
import com.baixiagu.takeout.order.vo.TimelineNodeVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * order_status_log 表
 */
@Mapper
public interface OrderStatusLogMapper {
    /**
     * 根据订单ID查询订单状态日志
     * @param orderId 订单ID
     * @return 订单状态日志列表
     */
    List<TimelineNodeVO> selectByOrderId(@Param("orderId") Long orderId);

    void insert(OrderStatusLog log);
}
