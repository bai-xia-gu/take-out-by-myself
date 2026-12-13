package com.baixiagu.takeout.shop.controller;

import com.baixiagu.takeout.common.PageResult;
import com.baixiagu.takeout.common.Result;
import com.baixiagu.takeout.product.vo.MenuVO;
import com.baixiagu.takeout.shop.dto.ShopQuery;
import com.baixiagu.takeout.shop.service.ShopService;
import com.baixiagu.takeout.shop.vo.ShopVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 店铺列表、详情、菜单、优惠券、热词
 */
@Tag(name = "店铺")
@RestController
@RequestMapping("/shops")
@RequiredArgsConstructor
public class ShopController {
    private final ShopService shopService;

    @GetMapping
    public Result<PageResult<ShopVO>> page(ShopQuery query){
        return Result.ok(shopService.page(query));
    }

    @GetMapping("/{shopId}")
    public Result<ShopVO> detail(@PathVariable Long shopId){
        return Result.ok(shopService.detail(shopId));
    }

    @GetMapping("/{shopId}/menu")
    public Result<MenuVO> menu(@PathVariable Long shopId){
        return Result.ok(shopService.menu(shopId));
    }
}
