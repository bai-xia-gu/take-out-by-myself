package com.baixiagu.takeout.merchant.service.impl;

import com.baixiagu.takeout.common.BizException;
import com.baixiagu.takeout.common.ErrorCode;
import com.baixiagu.takeout.common.PageResult;
import com.baixiagu.takeout.coupon.mapper.UserCouponMapper;
import com.baixiagu.takeout.merchant.dto.AdminRefundQuery;
import com.baixiagu.takeout.merchant.dto.RefundRejectRequest;
import com.baixiagu.takeout.merchant.service.AdminRefundService;
import com.baixiagu.takeout.merchant.vo.AdminRefundDetailVO;
import com.baixiagu.takeout.merchant.vo.AdminRefundVO;
import com.baixiagu.takeout.merchant.vo.RefundApproveVO;
import com.baixiagu.takeout.order.entity.Order;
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

import java.util.List;


@Service
@RequiredArgsConstructor
public class AdminRefundServiceImpl implements AdminRefundService {
    private final RefundMapper refundMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final OrderStatusLogMapper orderStatusLogMapper;
    private final UserCouponMapper userCouponMapper;

    @Override
    public PageResult<AdminRefundVO> page(Long shopId, AdminRefundQuery query) {
        query.normalize();
        PageHelper.startPage(query.getPage(), query.getSize());
        List<AdminRefundVO> rows = refundMapper.selectAdminPage(shopId,trimToNull(query.getStatus()));
        PageInfo<AdminRefundVO> pageInfo = new PageInfo<>(rows);
        return PageResult.of(query, pageInfo);
    }

    @Override
    public AdminRefundDetailVO detail(Long shopId, Long refundId) {
        Refund refund = requireRefund(shopId,refundId);
        Order order = orderMapper.selectById(refund.getOrderId());
        return AdminRefundDetailVO.builder()
                .refundId(String.valueOf(refund.getId()))
                .status(refund.getStatus())
                .amount(refund.getAmount())
                .reason(refund.getReason())
                .description(refund.getDescription())
                .images(refund.getImages())
                .rejectReason(refund.getRejectReason())
                .createdAt(refund.getCreatedAt())
                .handledAt(refund.getHandledAt())
                .orderNo(order.getOrderNo())
                .orderStatus(order.getStatus())
                .orderStatusText(OrderStatus.textOf(order.getStatus()))
                .items(orderItemMapper.selectByOrderId(order.getId()))
                .itemsTotal(order.getItemsTotal())
                .deliveryFee(order.getDeliveryFee())
                .discountAmount(order.getDiscountAmount())
                .payableAmount(order.getPayableAmount())
                .refundedAmount(order.getRefundedAmount())
                .receiverName(order.getReceiverName())
                .receiverPhone(order.getReceiverPhone())
                .receiverDetail(order.getReceiverDetail())
                .remark(order.getRemark())
                .timeline(orderStatusLogMapper.selectByOrderId(order.getId()))
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RefundApproveVO approve(Long shopId, Long refundId) {
        Refund refund = requireRefund(shopId,refundId);
        // 金额只认退款单，绝不接受前端传金额
        if(refundMapper.approve(refundId,shopId)==0){
            throw new BizException(ErrorCode.STATE_CONFLICT);
        }
        Order order = orderMapper.selectById(refund.getOrderId());
        orderMapper.addRefundedAmount(order.getId(),refund.getAmount());
        if(order.getUserCouponId()!=null){
            // 券未过期才退回，过期券退回也没用
            userCouponMapper.restore(order.getUserCouponId());
        }
        // 重查一次拿数据库写入的 handled_at，不用 Java 时间假装
        Refund handled = refundMapper.selectById(refundId);
        return RefundApproveVO.builder()
                .refundId(String.valueOf(refundId))
                .status(handled.getStatus())
                .amount(handled.getAmount())
                .handledAt(handled.getHandledAt())
                .build();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void reject(Long shopId, Long refundId, RefundRejectRequest request) {
        requireRefund(shopId,refundId); // 校验退款单是否存在且是当前店铺的
        int affected = refundMapper.reject(refundId,shopId,request.getRejectReason());
        if(affected==0){//退款单不存在或已被处理
            throw new BizException(ErrorCode.STATE_CONFLICT);
        }
    }

    /** 退款单不存在 40401，别家店 40301 */
    private Refund requireRefund(Long shopId, Long refundId) {
        Refund refund = refundMapper.selectById(refundId);
        if (refund == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        if (!refund.getShopId().equals(shopId)) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }
        return refund;
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
