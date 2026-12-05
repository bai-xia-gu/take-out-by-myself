package com.baixiagu.takeout.merchant.vo;

import com.baixiagu.takeout.order.vo.OrderItemVO;
import com.baixiagu.takeout.order.vo.RefundBriefVO;
import com.baixiagu.takeout.order.vo.TimelineNodeVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminOrderDetailVO {
    private String orderId;
    private String status;
    private String statusText;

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

    private String cancelReason;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
    private LocalDateTime completedAt;
    private LocalDateTime cancelledAt;

    private List<TimelineNodeVO> timeline;
    private List<RefundBriefVO> refunds;
}
