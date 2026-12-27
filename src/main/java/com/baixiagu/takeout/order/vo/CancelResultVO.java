package com.baixiagu.takeout.order.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 取消返回 {orderId, status, refundId?}
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CancelResultVO {

    private String orderId;
    private String status;
    /** 仅已支付订单取消时有值 */
    private String refundId;
}
