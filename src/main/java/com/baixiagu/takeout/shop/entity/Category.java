package com.baixiagu.takeout.shop.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 首页分类实体
 */
@Data
public class Category {

    private Long id;
    private String name;
    private String iconUrl;
    private int sort;
    private LocalDateTime createdAt;
}
