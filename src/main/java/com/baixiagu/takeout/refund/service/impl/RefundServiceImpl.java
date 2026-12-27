package com.baixiagu.takeout.refund.service.impl;

import com.baixiagu.takeout.common.BizException;
import com.baixiagu.takeout.common.ErrorCode;
import com.baixiagu.takeout.order.entity.Order;
import com.baixiagu.takeout.order.enums.OrderStatus;
import com.baixiagu.takeout.order.mapper.OrderMapper;
import com.baixiagu.takeout.refund.dto.ApplyRefundParams;
import com.baixiagu.takeout.refund.entity.Refund;
import com.baixiagu.takeout.refund.mapper.RefundMapper;
import com.baixiagu.takeout.refund.service.RefundService;
import com.baixiagu.takeout.refund.vo.RefundVO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 退款业务实现
 */
@Service
@RequiredArgsConstructor
public class RefundServiceImpl implements RefundService {
    private final RefundMapper refundMapper;
    private final OrderMapper orderMapper;
    private final ObjectMapper objectMapper;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public RefundVO apply(Long userId, String orderNo, ApplyRefundParams params) {
        Order order = requireOwnedOrder(userId, orderNo);
        if(!OrderStatus.COMPLETED.name().equals(order.getStatus())){
            throw new BizException(ErrorCode.ORDER_NOT_REFUNDABLE);
        }
        if(order.getPayableAmount() > 0 && order.getRefundedAmount() >= order.getPayableAmount()){
            throw new BizException(ErrorCode.ORDER_NOT_REFUNDABLE, "该订单已全额退款");
        }

        Refund refund = new Refund();
        refund.setOrderId(order.getId());
        refund.setUserId(userId);
        refund.setShopId(order.getShopId());
        refund.setAmount(order.getPayableAmount());   // 金额只认订单
        refund.setReason(params.getReason().trim());
        refund.setDescription(trimToNull(params.getDescription()));
        refund.setImages(toJson(params.getImages())); // null 或 '["/static/..."]'
        refund.setStatus("PENDING_REVIEW");

        // 插入退款申请
        int inserted = refundMapper.insertIfNoPending(refund);
        if (inserted == 0) {
            // 已有待审核退款单（并发时第二条 insert 也会落在这里）
            throw new BizException(ErrorCode.STATE_CONFLICT, "该订单已有待审核的退款申请");
        }
        return toVO(refundMapper.selectById(refund.getId()),order.getOrderNo());
    }

    @Override
    public List<RefundVO> list(Long userId, String orderId) {
        Order order = requireOwnedOrder(userId, orderId);
        return refundMapper.selectByOrderId(order.getId()).stream()
                .map(r -> toVO(r, order.getOrderNo()))
                .toList();
    }

    private Order requireOwnedOrder(Long userId, String orderNo){
        Order order = orderMapper.selectByOrderNo(orderNo);
        if (order == null) {
            throw new BizException(ErrorCode.ORDER_NOT_FOUND);
        }
        if (!order.getUserId().equals(userId)) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }
        return order;
    }

    private RefundVO toVO(Refund refund, String orderNo){
        return RefundVO.builder()
                .refundId(String.valueOf(refund.getId()))
                .orderId(orderNo)
                .orderNo(orderNo)
                .shopId(String.valueOf(refund.getShopId()))
                .amount(refund.getAmount())
                .reason(refund.getReason())
                .description(refund.getDescription())
                .images(parseImages(refund.getImages()))
                .status(refund.getStatus())
                .statusText(refundStatusText(refund.getStatus()))
                .rejectReason(refund.getRejectReason())
                .createdAt(refund.getCreatedAt())
                .handledAt(refund.getHandledAt())
                .build();
    }

    private String refundStatusText(String status){
        return switch (status) {
            case "PENDING_REVIEW" -> "待商家审核";
            case "REFUNDED" -> "已退款";
            case "REJECTED" -> "已拒绝";
            default -> status;
        };
    }

    // 序列化凭证图 凭证图用来展示退款申请的凭证
    private String toJson(List<String> images){
        if(images == null || images.isEmpty()){
            return null;
        }
        try {
            return objectMapper.writeValueAsString(images);
        } catch (JsonProcessingException e) {
            throw new BizException(ErrorCode.INTERNAL_ERROR, "凭证图序列化失败");
        }
    }

    // 解析凭证图
    private List<String> parseImages(String raw){
        if(raw == null || raw.isBlank()){
            return List.of();
        }
        try{
            return objectMapper.readValue(raw, new TypeReference<List<String>>(){} );
        }catch (Exception e){
            return List.of();
        }
    }

    private String trimToNull(String value){
        return value == null || value.isBlank() ? null : value.trim();
    }

}
