package com.baixiagu.takeout.shop.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 店铺实体
 */
@Data
public class Shop {

    private Long id;
    private String name;
    private String coverUrl;
    private String logoUrl;
    private BigDecimal rating;
    private Integer monthSales;
    private Integer minOrderAmount;
    private Integer deliveryFee;
    private Integer estimatedMinutes;
    /** OPEN / CLOSED */
    private String businessStatus;
    private LocalDateTime nextOpenTime;
    private Long categoryId;
    private String notice;
    private Integer deleted;
}
