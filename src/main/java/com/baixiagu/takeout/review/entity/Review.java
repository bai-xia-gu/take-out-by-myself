package com.baixiagu.takeout.review.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评价实体
 */
@Data
public class Review {

    private Long id;
    private Long orderId;
    private Long userId;
    private Long shopId;
    private Integer rating;
    private String content;
    /** JSON 字符串 */
    private String images;
    private String replyContent;
    private LocalDateTime replyTime;
    private LocalDateTime createdAt;
}
