package com.baixiagu.takeout.merchant.vo;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdminReviewVO {

    private String reviewId;
    private String orderNo;
    private String userNickname;
    private int rating;
    private String content;
    /** 原样透传 JSON 字符串 */
    private String images;
    private String replyContent;
    private LocalDateTime replyTime;
    private LocalDateTime createdAt;
}
