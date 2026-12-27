package com.baixiagu.takeout.order.service;

import com.baixiagu.takeout.common.PageResult;
import com.baixiagu.takeout.order.dto.CancelOrderParams;
import com.baixiagu.takeout.order.dto.OrderQuery;
import com.baixiagu.takeout.order.dto.PreviewOrderParams;
import com.baixiagu.takeout.order.dto.SubmitOrderParams;
import com.baixiagu.takeout.order.vo.*;

/**
 * 订单业务接口
 */
public interface OrderService {
    OrderPreviewVO preview(Long userId, PreviewOrderParams params);

    SubmitOrderResultVO submit(Long userId, SubmitOrderParams params);

    PageResult<OrderBriefVO> page(Long userId, OrderQuery query);

    PayResultVO pay(Long userId, String orderNo);

    OrderVO detail(Long userId, String orderId);

    CancelResultVO cancel(Long userId, String orderId, CancelOrderParams params);
}
