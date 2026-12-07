package com.baixiagu.takeout.merchant.vo;


import com.baixiagu.takeout.order.vo.OrderItemVO;
import com.baixiagu.takeout.order.vo.TimelineNodeVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AdminRefundDetailVO {

    private String refundId;
    private String status;
    private int amount;
    private String reason;
    private String description;
    /** 原样透传 JSON 字符串，前端自行 JSON.parse */
    private String images;
    private String rejectReason;
    private LocalDateTime createdAt;
    private LocalDateTime handledAt;

    private String orderNo;
    private String orderStatus;
    private String orderStatusText;

    private List<OrderItemVO> items;
    private int itemsTotal;
    private int deliveryFee;
    private int discountAmount;
    private int payableAmount;
    private int refundedAmount;

    private String receiverName;
    private String receiverPhone;
    private String receiverDetail;
    private String remark;

    private List<TimelineNodeVO> timeline;
}
