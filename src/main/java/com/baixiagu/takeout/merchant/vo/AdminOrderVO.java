package com.baixiagu.takeout.merchant.vo;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminOrderVO {

    private String orderId;
    private String status;
    /** 由 Service 按 OrderStatus 填，SQL 不查 */
    private String statusText;
    /** 如「麻辣香锅（单人份）×1」 */
    private String itemsBrief;
    private int payableAmount;
    private String receiverName;
    private String receiverPhone;
    private LocalDateTime createdAt;
    /** 最新一条退款单的状态，没有退款单时为 null */
    private String refundStatus;
}
