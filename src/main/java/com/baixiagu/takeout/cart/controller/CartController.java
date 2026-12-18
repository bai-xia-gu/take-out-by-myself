package com.baixiagu.takeout.cart.controller;

import com.baixiagu.takeout.auth.UserContext;
import com.baixiagu.takeout.cart.dto.AddCartParams;
import com.baixiagu.takeout.cart.dto.ReplaceCartParams;
import com.baixiagu.takeout.cart.dto.UpdateQuantityParams;
import com.baixiagu.takeout.cart.service.CartService;
import com.baixiagu.takeout.cart.vo.CartVO;
import com.baixiagu.takeout.common.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 购物车增删改查、清空、整单替换
 */
@Tag(name = "购物车")
@RestController
@RequestMapping("/user/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;

    private Long userId(){
        return UserContext.require().id();
    }

    @GetMapping
    public Result<CartVO> detail(){
        return Result.ok(cartService.detail(userId()));
    }

    @PostMapping("/items")
    public Result<CartVO> add(@RequestBody AddCartParams params){
        return Result.ok(cartService.add(userId(), params));
    }

    @PostMapping("/items/{cartItemId}")
    public Result<CartVO> updateQuantity(@PathVariable Long cartItemId, @Valid @RequestBody UpdateQuantityParams params){
        return Result.ok(cartService.updateQuantity(userId(), cartItemId, params.getQuantity()));
    }

    @DeleteMapping("/items/{cartItemId}")
    public Result<CartVO> remove(@PathVariable Long cartItemId){
        return Result.ok(cartService.remove(userId(), cartItemId));
    }

    @DeleteMapping
    public Result<Void> clear(){
        cartService.clear(userId());
        return Result.ok();
    }

    @PutMapping
    public Result<CartVO> replace(@RequestBody @Valid ReplaceCartParams params){
        return Result.ok(cartService.replace(userId(), params));
    }
}
