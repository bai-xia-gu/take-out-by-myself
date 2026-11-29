package com.baixiagu.takeout.merchant.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class SpecGroupParam {

    @NotBlank(message = "规格组名称不能为空")
    @Size(max = 32, message = "规格组名称不能超过 32 字")
    private String name;

    /** SINGLE / MULTI */
    @NotBlank(message = "规格组类型不能为空")
    private String type;

    /** 单选组必须为 true，多选组必须为 false；不传按类型推导 */
    private Boolean required;

    @Valid
    private List<SpecOptionParam> options;
}
