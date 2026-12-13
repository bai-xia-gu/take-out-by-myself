package com.baixiagu.takeout.product.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 菜单中的一个分类分组
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MenuCategoryVO {

    private String categoryId;
    private String name;
    private int sort;
    private List<ProductVO> products;
}
