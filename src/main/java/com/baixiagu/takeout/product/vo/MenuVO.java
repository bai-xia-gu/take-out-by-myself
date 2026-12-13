package com.baixiagu.takeout.product.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 店铺菜单：分类 + 商品
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuVO {

    private String shopId;
    private List<MenuCategoryVO> categories;
}
