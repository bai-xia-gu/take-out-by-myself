package com.baixiagu.takeout.merchant.service;

import com.baixiagu.takeout.common.PageResult;
import com.baixiagu.takeout.merchant.dto.AdminOrderQuery;
import com.baixiagu.takeout.merchant.dto.RejectRequest;
import com.baixiagu.takeout.merchant.vo.AdminOrderDetailVO;
import com.baixiagu.takeout.merchant.vo.AdminOrderVO;
import com.baixiagu.takeout.merchant.vo.OrderStatusVO;
import com.baixiagu.takeout.merchant.vo.RejectResultVO;
import jakarta.validation.Valid;

public interface AdminOrderService {

    PageResult<AdminOrderVO> page(Long shopId, AdminOrderQuery query);

    AdminOrderDetailVO detail(Long aLong, String orderId);

    OrderStatusVO accept(Long aLong, String orderId);

    RejectResultVO reject(Long shopId, String orderId, @Valid RejectRequest request);

    OrderStatusVO deliver(Long shopId, String orderId);

    OrderStatusVO complete(Long shopId, String orderId);
}
