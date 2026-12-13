package com.baixiagu.takeout.shop.mapper;

import com.baixiagu.takeout.shop.vo.CategoryVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * category 表
 */
@Mapper
public interface CategoryMapper {
    List<CategoryVO> selectAll();

    // TODO 方法名与 resources/mapper/CategoryMapper.xml 的 id 一一对应
}
