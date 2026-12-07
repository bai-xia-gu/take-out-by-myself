package com.baixiagu.takeout.merchant.vo;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RefundApproveVO {

    private String refundId;
    private String status;
    private int amount;
    private LocalDateTime handledAt;
}
