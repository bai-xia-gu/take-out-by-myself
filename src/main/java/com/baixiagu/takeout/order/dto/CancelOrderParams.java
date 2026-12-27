package com.baixiagu.takeout.order.dto;

import lombok.Data;

/**
 * 取消订单入参 {reason}
 */
@Data
public class CancelOrderParams {

    /** 不传默认「用户主动取消」 */
    private String reason;
}
