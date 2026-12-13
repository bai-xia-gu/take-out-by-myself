package com.baixiagu.takeout.search.controller;

import com.baixiagu.takeout.common.Result;
import com.baixiagu.takeout.search.service.SearchService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 店铺与商品搜索
 */
@Tag(name = "搜索")
@RestController
@RequestMapping("/search")
@RequiredArgsConstructor
public class SearchController {
    private final SearchService searchService;

    @GetMapping("/hotwords")
    public Result<List<String>> hotwords(){
        return Result.ok(searchService.hotwords());
    }
}
