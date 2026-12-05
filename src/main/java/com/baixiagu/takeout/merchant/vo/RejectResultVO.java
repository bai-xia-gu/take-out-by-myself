package com.baixiagu.takeout.merchant.vo;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RejectResultVO {

    private String orderId;
    private String status;
    private String refundId;
}
