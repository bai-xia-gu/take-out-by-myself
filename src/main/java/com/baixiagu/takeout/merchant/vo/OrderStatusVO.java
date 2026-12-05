package com.baixiagu.takeout.merchant.vo;


import com.baixiagu.takeout.order.vo.TimelineNodeVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderStatusVO {

    private String orderId;
    private String status;
    private String statusText;
    private List<TimelineNodeVO> timeline;
}
