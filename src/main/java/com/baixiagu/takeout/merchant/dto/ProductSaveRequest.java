package com.baixiagu.takeout.merchant.dto;


import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class ProductSaveRequest {

    @NotBlank(message = "商品名不能为空")
    @Size(max = 40, message = "商品名不能超过 40 字")
    private String name;

    @NotBlank(message = "商品图片不能为空")
    @Size(max = 512, message = "图片地址过长")
    private String imageUrl;

    // 表结构是 VARCHAR(255)，文档写的 300 会超长，这里按 255
    @Size(max = 255, message = "描述不能超过 255 字")
    private String description;

    @NotNull(message = "价格不能为空")
    @Min(value = 1, message = "价格必须大于 0")
    private Integer price;

    @NotBlank(message = "分类不能为空")
    private String categoryId;

    /** 不传 = 没有规格；编辑时不传 = 保持原规格 */
    @Valid
    private List<SpecGroupParam> specGroups;
}
