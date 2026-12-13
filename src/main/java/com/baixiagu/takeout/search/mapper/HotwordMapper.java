package com.baixiagu.takeout.search.mapper;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * search_hotword 表
 */
@Mapper
public interface HotwordMapper {
    List<String> selectWords();

    // TODO 方法名与 resources/mapper/HotwordMapper.xml 的 id 一一对应
}
