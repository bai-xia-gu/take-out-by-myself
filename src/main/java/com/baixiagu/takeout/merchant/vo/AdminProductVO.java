package com.baixiagu.takeout.merchant.vo;


import com.baixiagu.takeout.product.vo.SpecGroupVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminProductVO {

    private String productId;
    private String categoryId;
    private String categoryName;
    private String name;
    private String imageUrl;
    private String description;

    /** 基础价（分） */
    private int price;
    /** 有规格组时为 true，前端显示「起」 */
    private boolean priceFrom;
    private int monthSales;
    private String status;
    private boolean soldOut;
    private int sort;

    /** 列表和编辑弹窗共用：编辑时前端不再单独请求详情 */
    private List<SpecGroupVO> specGroups;
}
