package com.baixiagu.takeout.merchant.service;

import com.baixiagu.takeout.common.PageResult;
import com.baixiagu.takeout.merchant.dto.AdminRefundQuery;
import com.baixiagu.takeout.merchant.dto.RefundRejectRequest;
import com.baixiagu.takeout.merchant.vo.AdminRefundDetailVO;
import com.baixiagu.takeout.merchant.vo.AdminRefundVO;
import com.baixiagu.takeout.merchant.vo.RefundApproveVO;
import jakarta.validation.Valid;

public interface AdminRefundService {

    /**
     * 分页查询退款订单
     * @param shopId 店铺ID
     * @param query 查询参数
     * @return 分页结果
     */
    PageResult<AdminRefundVO> page(Long shopId, AdminRefundQuery query);

    /**
     * 查询退款订单详情
     * @param shopId 店铺ID
     * @param refundId 退款订单ID
     * @return 退款订单详情
     */
    AdminRefundDetailVO detail(Long shopId, Long refundId);

    /**
     * 处理退款订单
     * @param shopId 店铺ID
     * @param refundId 退款订单ID
     * @return 处理结果
     */
    RefundApproveVO approve(Long shopId, Long refundId);

    /**
     * 拒绝退款订单
     * @param shopId 店铺ID
     * @param refundId 退款订单ID
     * @param request 拒绝参数
     * @return 处理结果
     */
    void reject(Long shopId, Long refundId, @Valid RefundRejectRequest request);
}
