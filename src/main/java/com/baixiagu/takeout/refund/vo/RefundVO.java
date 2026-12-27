package com.baixiagu.takeout.refund.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 退款返回对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefundVO {

    private String refundId;
    /** 对外订单号（= orderId） */
    private String orderId;
    private String orderNo;
    private String shopId;
    private int amount;
    private String reason;
    private String description;
    /** 库里是 JSON 字符串，返回时转成数组 */
    private List<String> images;
    private String status;
    private String statusText;
    private String rejectReason;
    private LocalDateTime createdAt;
    private LocalDateTime handledAt;
}
