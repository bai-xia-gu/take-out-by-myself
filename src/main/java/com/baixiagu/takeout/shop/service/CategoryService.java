package com.baixiagu.takeout.shop.service;

import com.baixiagu.takeout.shop.vo.CategoryVO;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 分类业务接口
 */
@Service
public interface CategoryService {
    List<CategoryVO> list();

    // TODO 声明方法
}
