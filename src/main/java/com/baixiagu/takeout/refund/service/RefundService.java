package com.baixiagu.takeout.refund.service;

import com.baixiagu.takeout.refund.dto.ApplyRefundParams;
import com.baixiagu.takeout.refund.vo.RefundVO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 退款业务接口
 */
public interface RefundService {

    RefundVO apply(Long userId, String orderId, @Valid ApplyRefundParams params);


    List<RefundVO> list(Long userId, String orderId);
}
