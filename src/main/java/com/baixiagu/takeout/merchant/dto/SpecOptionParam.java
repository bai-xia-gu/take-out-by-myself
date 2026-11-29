package com.baixiagu.takeout.merchant.dto;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SpecOptionParam {


    @NotBlank(message = "选项名称不能为空")
    @Size(max = 32, message = "选项名称不能超过 32 字")
    private String name;

    @Min(value = 0, message = "加价不能为负")
    private Integer priceDelta;
}
