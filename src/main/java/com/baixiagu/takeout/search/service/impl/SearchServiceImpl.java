package com.baixiagu.takeout.search.service.impl;

import com.baixiagu.takeout.search.mapper.HotwordMapper;
import com.baixiagu.takeout.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 搜索业务实现
 */
@Service
@RequiredArgsConstructor
public class SearchServiceImpl implements SearchService {
    private final HotwordMapper hotwordMapper;
    @Override
    public List<String> hotwords() {
        return hotwordMapper.selectWords();
    }


}
