package com.baixiagu.takeout.merchant.service.impl;

import com.baixiagu.takeout.common.PageResult;
import com.baixiagu.takeout.coupon.mapper.UserCouponMapper;
import com.baixiagu.takeout.merchant.dto.AdminRefundQuery;
import com.baixiagu.takeout.merchant.service.AdminRefundService;
import com.baixiagu.takeout.merchant.vo.AdminRefundVO;
import com.baixiagu.takeout.order.mapper.OrderItemMapper;
import com.baixiagu.takeout.order.mapper.OrderMapper;
import com.baixiagu.takeout.order.mapper.OrderStatusLogMapper;
import com.baixiagu.takeout.refund.mapper.RefundMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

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

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
