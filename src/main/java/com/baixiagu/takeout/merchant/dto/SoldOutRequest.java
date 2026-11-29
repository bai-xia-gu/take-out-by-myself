package com.baixiagu.takeout.merchant.dto;


import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SoldOutRequest {

    @NotNull(message = "是否售罄不能为空")
    private Boolean soldOut;
}
