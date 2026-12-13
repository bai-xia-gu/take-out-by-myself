package com.baixiagu.takeout.shop.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 分类返回对象
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CategoryVO {

    private String categoryId;
    private String name;
    private String iconUrl;
    private int sort;
}
