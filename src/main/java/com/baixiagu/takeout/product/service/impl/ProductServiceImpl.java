package com.baixiagu.takeout.product.service.impl;

import com.baixiagu.takeout.common.BizException;
import com.baixiagu.takeout.common.ErrorCode;
import com.baixiagu.takeout.common.PageResult;
import com.baixiagu.takeout.merchant.dto.AdminSpecRow;
import com.baixiagu.takeout.product.dto.ProductSearchQuery;
import com.baixiagu.takeout.product.entity.SpecGroup;
import com.baixiagu.takeout.product.mapper.ProductMapper;
import com.baixiagu.takeout.product.mapper.SpecMapper;
import com.baixiagu.takeout.product.service.ProductService;
import com.baixiagu.takeout.product.vo.ProductSearchVO;
import com.baixiagu.takeout.product.vo.ProductVO;
import com.baixiagu.takeout.product.vo.SpecGroupVO;
import com.baixiagu.takeout.product.vo.SpecOptionVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 商品业务实现
 */
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    private final ProductMapper productMapper;
    private final SpecMapper specMapper;


    @Override
    public ProductVO detail(Long productId) {
        ProductVO product = productMapper.selectDetailById(productId);
        if(product == null || !"ON_SALE".equals(product.getStatus())){
            throw new BizException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        product.setSpecGroups(loadSpecs(productId)); // 加载商品规格
        // 购物车是阶段 6，这里先固定 0，接口字段先占位
        product.setInCartQuantity(0);
        return product;
    }

    @Override
    public PageResult<ProductSearchVO> search(ProductSearchQuery query) {
        String keyword = trimToNull(query.getKeyword());
        if(keyword == null){
            throw new BizException(ErrorCode.PARAM_MISSING, "keyword 不能为空");
        }
        query.normalize();
        PageHelper.startPage(query.getPage(),query.getSize());
        List<ProductSearchVO> rows = productMapper.search(query);
        return PageResult.of(query,new PageInfo<>(rows));
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private List<SpecGroupVO> loadSpecs(Long productId) {
        List<AdminSpecRow> rows = specMapper.selectRowsByProductIds(List.of(productId));
        Map<Long, SpecGroupVO> groups = new LinkedHashMap<>();
        for (AdminSpecRow row : rows) {
            SpecGroupVO group = groups.computeIfAbsent(row.getGroupId(), id -> SpecGroupVO.builder()
                    .groupId(String.valueOf(id))
                    .name(row.getGroupName())
                    .type(row.getType())
                    .required(Boolean.TRUE.equals(row.getRequired()))
                    .options(new ArrayList<>())
                    .build());
            if (row.getOptionId() != null) {
                group.getOptions().add(SpecOptionVO.builder()
                        .optionId(String.valueOf(row.getOptionId()))
                        .name(row.getOptionName())
                        .priceDelta(row.getPriceDelta() == null ? 0 : row.getPriceDelta())
                        .build());
            }
        }
        return new ArrayList<>(groups.values());
    }

}
