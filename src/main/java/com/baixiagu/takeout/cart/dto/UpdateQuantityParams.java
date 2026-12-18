package com.baixiagu.takeout.cart.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 修改数量入参 {quantity}
 */
@Data
public class UpdateQuantityParams {

    @NotNull(message = "quantity 不能为空")
    @Min(value = 0, message = "quantity 不能为负")
    private Integer quantity;
}
