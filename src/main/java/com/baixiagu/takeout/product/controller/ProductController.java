package com.baixiagu.takeout.product.controller;

import com.baixiagu.takeout.common.PageResult;
import com.baixiagu.takeout.common.Result;
import com.baixiagu.takeout.product.dto.ProductSearchQuery;
import com.baixiagu.takeout.product.service.ProductService;
import com.baixiagu.takeout.product.vo.ProductSearchVO;
import com.baixiagu.takeout.product.vo.ProductVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商品详情、店铺菜单、搜索
 */
@Tag(name = "商品")
@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @GetMapping("/{productId}")
    public Result<ProductVO> detail(@PathVariable Long productId){
        return Result.ok(productService.detail(productId));
    }

    @GetMapping("/search")
    public Result<PageResult<ProductSearchVO>> search(ProductSearchQuery query){
        return Result.ok(productService.search(query));
    }
}
