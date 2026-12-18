package com.baixiagu.takeout.cart.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;
/**
 * 整单替换入参（结算页重新下单用）
 */
@Data
public class ReplaceCartParams {

    @NotBlank(message = "shopId 不能为空")
    private String shopId;

    @NotEmpty(message = "items 不能为空")
    @Valid
    private List<CartItemParam> items;
}
