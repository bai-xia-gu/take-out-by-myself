package com.baixiagu.takeout.shop.service.impl;

import com.baixiagu.takeout.common.BizException;
import com.baixiagu.takeout.common.ErrorCode;
import com.baixiagu.takeout.common.PageResult;
import com.baixiagu.takeout.merchant.dto.AdminSpecRow;
import com.baixiagu.takeout.product.mapper.ProductMapper;
import com.baixiagu.takeout.product.mapper.SpecMapper;
import com.baixiagu.takeout.product.vo.*;
import com.baixiagu.takeout.shop.dto.ShopQuery;
import com.baixiagu.takeout.shop.mapper.ShopMapper;
import com.baixiagu.takeout.shop.service.ShopService;
import com.baixiagu.takeout.shop.vo.ShopVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 店铺业务实现
 */
@Service
@RequiredArgsConstructor
public class ShopServiceImpl implements ShopService {

    private static final Set<String> SORTS = Set.of("DEFAULT", "RATING", "SALES");
    private final ShopMapper shopMapper;
    private final ProductMapper productMapper;
    private final SpecMapper specMapper;

    @Override
    public PageResult<ShopVO> page(ShopQuery query) {
        query.normalize();
        String sort = normalizedSort(query.getSort());
        PageHelper.startPage(query.getPage(),query.getSize());
        List<ShopVO> rows = shopMapper.selectPage(
                trimToNull(query.getKeyword()),
                parseIdOrNull(query.getCategoryId()),
                sort);
        return PageResult.of(query,new PageInfo<>(rows));
    }

    @Override
    public ShopVO detail(Long shopId) {
        ShopVO shop = shopMapper.selectById(shopId);
        if(shop == null){
            throw new BizException(ErrorCode.SHOP_NOT_FOUND);
        }
        shop.setCouponCount(shopMapper.selectCouponCount(shopId)); // 查询优惠券数量, 并设置到店铺信息中
        return shop;
    }

    @Override
    public MenuVO menu(Long shopId) {
        if(shopMapper.selectById(shopId) == null){
            throw new BizException(ErrorCode.SHOP_NOT_FOUND);
        }
        List<MenuCategoryVO> categories = shopMapper.selectMenuCategories(shopId); // 查询店铺分类
        List<ProductVO> products = productMapper.selectMenuByShopId(shopId); // 查询店铺菜单
        fillSpecs(products); // 填充商品规格

        Map<String,List<ProductVO>> byCategory = products.stream()
                .collect(Collectors.groupingBy(ProductVO::getCategoryId, LinkedHashMap::new,Collectors.toList()));

        categories.forEach(c -> c.setProducts(byCategory.getOrDefault(c.getCategoryId(), List.of())));

        categories.removeIf(c -> c.getProducts().isEmpty());
        return MenuVO.builder()
                .shopId(String.valueOf(shopId))
                .categories(categories)
                .build();
    }

    private void fillSpecs(List<ProductVO> products) {
        if (products.isEmpty()) {
            return;
        }
        // 1. 收集 productId → 一次 IN 查询
        List<Long> productIds = products.stream()
                .map(product -> Long.valueOf(product.getProductId()))
                .toList();
        // 2. 按 productId 分组成 Map<Long, List<AdminSpecRow>>
        Map<Long, List<AdminSpecRow>> grouped = specMapper.selectRowsByProductIds(productIds)
                .stream()
                .collect(Collectors.groupingBy(AdminSpecRow::getProductId,
                        LinkedHashMap::new, Collectors.toList()));

        // 3. 每个 product 内部：按 groupId 用 LinkedHashMap 归并成 SpecGroupVO
        for (ProductVO product : products) {
            Map<Long, SpecGroupVO> groups = new LinkedHashMap<>();
            for (AdminSpecRow row : grouped.getOrDefault(Long.valueOf(product.getProductId()), List.of())) {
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
            product.setSpecGroups(new ArrayList<>(groups.values()));
        }
    }

    private String normalizedSort(String sort) {
        if (sort == null || sort.isBlank()) { // 默认排序
            return "DEFAULT";
        }
        if(!SORTS.contains(sort)){ // 排序参数错误
            throw new BizException(ErrorCode.PARAM_INVALID, "sort 只能是 DEFAULT、RATING、SALES");
        }
        return sort;
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
    private Long parseIdOrNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return parseId(value);
    }

    private Long parseId(String value) {
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException e) {
            throw new BizException(ErrorCode.PARAM_INVALID, "ID 格式不正确");
        }
    }

}
