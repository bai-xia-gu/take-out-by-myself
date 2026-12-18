package com.baixiagu.takeout.cart.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 加入购物车入参 {productId, specOptionIds, quantity}
 */
@Data
public class AddCartParams {

    @NotBlank(message = "shopId 不能为空")
    private String shopId;

    @NotBlank(message = "productId 不能为空")
    private String productId;

    private List<SelectedOptionParam> selectedOptions;

    @NotNull(message = "quantity 不能为空")
    @Min(value = 1, message = "quantity 至少为 1")
    private Integer quantity;
}
