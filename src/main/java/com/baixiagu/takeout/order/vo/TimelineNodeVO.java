package com.baixiagu.takeout.order.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 订单时间轴节点
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class TimelineNodeVO {

    private String status;
    private String statusText;
    private LocalDateTime createdAt;
}
