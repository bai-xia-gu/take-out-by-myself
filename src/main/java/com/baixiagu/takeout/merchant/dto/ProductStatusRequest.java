package com.baixiagu.takeout.merchant.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class ProductStatusRequest {

    @NotBlank(message = "状态不能为空")
    @Pattern(regexp = "ON_SALE|OFF_SHELF", message = "状态只能是 ON_SALE 或 OFF_SHELF")
    private String status;
}
