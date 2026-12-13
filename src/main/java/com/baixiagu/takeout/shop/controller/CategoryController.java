package com.baixiagu.takeout.shop.controller;

import com.baixiagu.takeout.common.Result;
import com.baixiagu.takeout.shop.service.CategoryService;
import com.baixiagu.takeout.shop.vo.CategoryVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 首页分类
 */
@Tag(name = "分类")
@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public Result<List<CategoryVO>> list(){
        return Result.ok(categoryService.list());
    }
}
