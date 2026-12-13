package com.baixiagu.takeout.shop.service.impl;

import com.baixiagu.takeout.shop.mapper.CategoryMapper;
import com.baixiagu.takeout.shop.service.CategoryService;
import com.baixiagu.takeout.shop.vo.CategoryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 分类业务实现
 */
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    private final CategoryMapper categoryMapper;
    @Override
    public List<CategoryVO> list() {
        return categoryMapper.selectAll();
    }

}
