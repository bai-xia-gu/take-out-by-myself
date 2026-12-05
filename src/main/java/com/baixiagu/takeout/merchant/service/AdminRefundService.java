package com.baixiagu.takeout.merchant.service;

import com.baixiagu.takeout.common.PageResult;
import com.baixiagu.takeout.merchant.dto.AdminRefundQuery;
import com.baixiagu.takeout.merchant.vo.AdminRefundVO;

public interface AdminRefundService {

    /**
     * 分页查询退款订单
     * @param shopId 店铺ID
     * @param query 查询参数
     * @return 分页结果
     */
    PageResult<AdminRefundVO> page(Long shopId, AdminRefundQuery query);
}
