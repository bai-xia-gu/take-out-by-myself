package com.baixiagu.takeout.merchant.service.impl;

import com.baixiagu.takeout.common.BizException;
import com.baixiagu.takeout.common.ErrorCode;
import com.baixiagu.takeout.common.PageResult;
import com.baixiagu.takeout.coupon.mapper.UserCouponMapper;
import com.baixiagu.takeout.merchant.dto.AdminOrderQuery;
import com.baixiagu.takeout.merchant.dto.RejectRequest;
import com.baixiagu.takeout.merchant.service.AdminOrderService;
import com.baixiagu.takeout.merchant.vo.AdminOrderDetailVO;
import com.baixiagu.takeout.merchant.vo.AdminOrderVO;
import com.baixiagu.takeout.merchant.vo.OrderStatusVO;
import com.baixiagu.takeout.merchant.vo.RejectResultVO;
import com.baixiagu.takeout.order.entity.Order;
import com.baixiagu.takeout.order.entity.OrderStatusLog;
import com.baixiagu.takeout.order.enums.OrderStatus;
import com.baixiagu.takeout.order.mapper.OrderItemMapper;
import com.baixiagu.takeout.order.mapper.OrderMapper;
import com.baixiagu.takeout.order.mapper.OrderStatusLogMapper;
import com.baixiagu.takeout.refund.entity.Refund;
import com.baixiagu.takeout.refund.mapper.RefundMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;


@Service
@RequiredArgsConstructor
public class AdminOrderServiceImpl implements AdminOrderService {
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final OrderStatusLogMapper orderStatusLogMapper;
    private final RefundMapper refundMapper;
    private final UserCouponMapper userCouponMapper;

    /** 订单列表 */
    @Override
    public PageResult<AdminOrderVO> page(Long shopId, AdminOrderQuery query) {
        query.normalize(); // 校验参数
        String tab = normalizeTab(query.getTab());
        PageHelper.startPage(query.getPage(), query.getSize());
        List<AdminOrderVO> rows = orderMapper.selectAdminPage(shopId, tab, trimToNull(query.getKeyword()));
        PageInfo<AdminOrderVO> pageInfo = new PageInfo<>(rows);
        rows.forEach(row -> row.setStatusText(OrderStatus.textOf(row.getStatus())));
        return PageResult.of(query,pageInfo);
    }

    /** 订单详情 */
    @Override
    public AdminOrderDetailVO detail(Long shopId, String orderId) {
        Order order = requireOrder(shopId, orderId);
        return AdminOrderDetailVO.builder()
                .orderId(order.getOrderNo())
                .status(order.getStatus())
                .statusText(OrderStatus.textOf(order.getStatus()))
                .items(orderItemMapper.selectByOrderId(order.getId())) // 订单详情里的商品列表
                .itemsTotal(order.getItemsTotal())
                .deliveryFee(order.getDeliveryFee())
                .discountAmount(order.getDiscountAmount())
                .payableAmount(order.getPayableAmount())
                .refundedAmount(order.getRefundedAmount())
                .receiverName(order.getReceiverName())
                .receiverPhone(order.getReceiverPhone())
                .receiverDetail(order.getReceiverDetail())
                .remark(order.getRemark())
                .cancelReason(order.getCancelReason())
                .createdAt(order.getCreatedAt())
                .paidAt(order.getPaidAt())
                .completedAt(order.getCompletedAt())
                .cancelledAt(order.getCancelledAt())
                .timeline(orderStatusLogMapper.selectByOrderId(order.getId())) // 订单详情里的时间线
                .refunds(refundMapper.selectBriefByOrderId(order.getId())) // 订单详情里的退款摘要
                .build();
    }

    /** 接单 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderStatusVO accept(Long shopId, String orderId) {
        Order order = requireOrder(shopId, orderId);
        int affected = orderMapper.updateStatus(order.getId(),shopId,"PENDING_ACCEPT", "PREPARING"); // 改状态
        if(affected == 0){ // 0 表示订单不存在或状态不是 PENDING_ACCEPT
            throw new BizException(ErrorCode.STATE_CONFLICT);
        }
        addTimeline(order.getId(), OrderStatus.PREPARING); // 写时间轴
        return statusResult(order,OrderStatus.PREPARING); // 订单状态结果
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RejectResultVO reject(Long shopId, String orderId, RejectRequest request) {
        Order order = requireOrder(shopId, orderId);
        String reason = request.getReason().trim();

        // ① 订单 待接单 -> 已取消，同时把已付金额记进 refunded_amount
        int affected = orderMapper.cancelByReject(order.getId(),shopId,reason);
        if(affected == 0){ // 0 表示订单不存在或状态不是 PENDING_ACCEPT
            throw new BizException(ErrorCode.STATE_CONFLICT);
        }

        // ② 生成一条已退款状态的退款单（模拟即时到账）
        Refund refund = new Refund();
        refund.setOrderId(order.getId());
        refund.setUserId(order.getUserId());
        refund.setShopId(shopId);
        refund.setAmount(order.getPayableAmount());
        refund.setReason("商家拒单：" + reason);
        refund.setStatus("REFUNDED");
        refund.setHandledAt(LocalDateTime.now());
        refundMapper.insert(refund);

        // ③ 用券的订单，券退回券包（未过期才退）
        if (order.getUserCouponId() != null) {
            userCouponMapper.restore(order.getUserCouponId());
        }

        // ④ 时间轴
        addTimeline(order.getId(), OrderStatus.CANCELLED); // 写时间轴

        return RejectResultVO.builder()
                .orderId(order.getOrderNo())
                .status(OrderStatus.CANCELLED.name())
                .refundId(String.valueOf(refund.getId()))
                .build();
    }

    /** 配送 */
    @Override
    public OrderStatusVO deliver(Long shopId, String orderId) {
        Order order = requireOrder(shopId, orderId);
        int affected = orderMapper.updateStatus(order.getId(), shopId, "PREPARING", "DELIVERING");
        if(affected == 0){ // 0 表示订单不存在或状态不是 PREPARING
            throw new BizException(ErrorCode.STATE_CONFLICT);
        }
        addTimeline(order.getId(), OrderStatus.DELIVERING); // 写时间轴
        return statusResult(order,OrderStatus.DELIVERING); // 订单状态结果
    }

    /** 完成 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderStatusVO complete(Long shopId, String orderId) {
        Order order = requireOrder(shopId, orderId);
        int affected = orderMapper.updateStatus(order.getId(), shopId, "DELIVERING", "COMPLETED");
        if(affected == 0){ // 0 表示订单不存在或状态不是 DELIVERING
            throw new BizException(ErrorCode.STATE_CONFLICT);
        }
        addTimeline(order.getId(), OrderStatus.COMPLETED); // 写时间轴
        return statusResult(order,OrderStatus.COMPLETED); // 订单状态结果
    }

    /** 改状态 + 写时间轴 必须在一个事务里 */
    private void addTimeline(Long orderId, OrderStatus status) {
        OrderStatusLog log = new OrderStatusLog();
        log.setOrderId(orderId);
        log.setStatus(status.name());
        log.setStatusText(status.getText());
        orderStatusLogMapper.insert(log);
    }

    /** 订单状态结果 */
    private OrderStatusVO statusResult(Order order, OrderStatus status) {
        return OrderStatusVO.builder()
                .orderId(order.getOrderNo())
                .status(status.name())
                .statusText(status.getText())
                .timeline(orderStatusLogMapper.selectByOrderId(order.getId()))
                .build();
    }

    /** 校验 tab */
    private String normalizeTab(String tab) {
        if(tab == null || tab.isEmpty()) {
            return "ALL";
        }
        if(!Set.of("ALL", "PENDING_ACCEPT", "PREPARING", "DELIVERING", "COMPLETED", "AFTER_SALE")
                .contains(tab)){
            throw new BizException(ErrorCode.PARAM_INVALID, "tab 不合法");
        }
        return tab;
    }

    /** 校验 keyword */
    private String trimToNull(String value) {
        if(value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    /** 404 与 403 分开：先按订单号查，再比店铺 */
    private Order requireOrder(Long shopId, String orderNo) {
        Order order = orderMapper.selectByOrderNo(orderNo);
        if(order == null) {
            throw new BizException(ErrorCode.ORDER_NOT_FOUND);
        }
        if(!order.getShopId().equals(shopId)){
            throw new BizException(ErrorCode.FORBIDDEN);
        }
        return order;
    }
}
