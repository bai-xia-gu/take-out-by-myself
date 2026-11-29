package com.baixiagu.takeout.merchant.dto;

import com.baixiagu.takeout.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;


@Data
@EqualsAndHashCode(callSuper = true) // 这个注解是为了在 PageQuery 中的字段也参与比较中
public class AdminProductQuery extends PageQuery {

    /** 商品名模糊 */
    private String keyword;

    /** 分类 ID，前端传字符串 */
    private String categoryId;

    /** ON_SALE / OFF_SHELF，不传为全部 */
    private String status;
}
