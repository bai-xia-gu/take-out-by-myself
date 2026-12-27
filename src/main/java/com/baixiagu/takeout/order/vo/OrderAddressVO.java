package com.baixiagu.takeout.order.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 订单收货信息快照
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderAddressVO {

    private String receiverName;
    private String phone;
    private String detail;
}
