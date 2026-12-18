package com.baixiagu.takeout.cart.service;

import com.baixiagu.takeout.cart.dto.AddCartParams;
import com.baixiagu.takeout.cart.dto.ReplaceCartParams;
import com.baixiagu.takeout.cart.vo.CartVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * 购物车业务接口
 */
public interface CartService {
    CartVO detail(Long aLong);

    CartVO add(Long aLong, AddCartParams params);

    CartVO updateQuantity(Long userId, Long cartItemId, @NotNull(message = "quantity 不能为空") @Min(value = 0, message = "quantity 不能为负") Integer quantity);

    CartVO remove(Long userId, Long cartItemId);

    void clear(Long userId);

    CartVO replace(Long userId, @Valid ReplaceCartParams params);
}
