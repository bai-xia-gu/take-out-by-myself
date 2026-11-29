package com.baixiagu.takeout.merchant.service.impl;

import com.baixiagu.takeout.common.BizException;
import com.baixiagu.takeout.common.ErrorCode;
import com.baixiagu.takeout.common.PageResult;
import com.baixiagu.takeout.merchant.dto.*;
import com.baixiagu.takeout.merchant.service.AdminProductService;
import com.baixiagu.takeout.merchant.vo.AdminProductVO;
import com.baixiagu.takeout.product.entity.Product;
import com.baixiagu.takeout.product.entity.SpecGroup;
import com.baixiagu.takeout.product.entity.SpecOption;
import com.baixiagu.takeout.product.vo.SpecGroupVO;
import com.baixiagu.takeout.product.vo.SpecOptionVO;
import com.baixiagu.takeout.product.mapper.ProductMapper;
import com.baixiagu.takeout.product.mapper.SpecMapper;
import com.baixiagu.takeout.shop.entity.ShopCategory;
import com.baixiagu.takeout.shop.mapper.ShopCategoryMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminProductServiceImpl implements AdminProductService {

    private final ProductMapper productMapper;
    private final SpecMapper specMapper;
    private final ShopCategoryMapper shopCategoryMapper;

    /**
     * 分页查询商品
     */
    @Override
    public PageResult<AdminProductVO> page(Long shopId, AdminProductQuery query) {

        query.normalize(); // query是 PageQuery 的子类，需要调用 normalize 方法
        //noinspection AutoCloseableUsed pagehelper 的 Page 实现了 Closeable，这是误报
        PageHelper.startPage(query.getPage(), query.getSize());
        List<AdminProductVO> rows = productMapper.selectAdminPage(
                shopId,
                trimToNull(query.getKeyword()),
                parseIdOrNull(query.getCategoryId()),
                trimToNull(query.getStatus()));
        PageInfo<AdminProductVO> pageInfo = new PageInfo<>(rows);
        fillSpecs(rows);
        return PageResult.of(query, pageInfo);
    }


    /**
     * 处理空串 → null
     */
    @SuppressWarnings("unused")
    private String trimToNull(String value){
        if(value==null||value.isBlank()){
            return null;
        }
        return value.trim();
    }
    /**
     * 前端「全部分类」传的是空串，空串要当没传，不能去 parseId
     */
    private Long parseIdOrNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return parseId(value);
    }

    /**
     * 解析 Long 类型的 ID
     */
    private Long parseId(String value) {
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException e) {
            throw new BizException(ErrorCode.PARAM_INVALID, "ID 格式不正确");
        }
    }

    /**
     * 填充商品规格
     */
    private void fillSpecs(List<AdminProductVO> products) {
        if (products.isEmpty()) {
            return;
        }
        List<Long> productIds = products.stream()
                .map(product -> Long.valueOf(product.getProductId()))
                .toList();
        Map<Long, List<AdminSpecRow>> grouped = specMapper.selectRowsByProductIds(productIds)
                .stream()
                .collect(Collectors.groupingBy(AdminSpecRow::getProductId,
                        LinkedHashMap::new, Collectors.toList()));

        for (AdminProductVO product : products) {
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

    /**
     * 创建商品
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AdminProductVO create(Long shopId, ProductSaveRequest request) {

        Long categoryId = parseId(request.getCategoryId());
        ShopCategory category = shopCategoryMapper.selectByIdAndShop(shopId,categoryId);
        if(category==null){
            throw new BizException(ErrorCode.PARAM_INVALID,"分类不存在或不属于该店铺");
        }
        validateSpecGroups(request.getSpecGroups());

        Product product = new Product();
        product.setShopId(shopId);
        product.setCategoryId(categoryId);
        product.setName(request.getName().trim());
        product.setImageUrl(request.getImageUrl().trim());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        // 有规格组，前端显示「起」
        product.setPriceFrom(request.getSpecGroups()==null||request.getSpecGroups().isEmpty()?0:1);
        product.setMonthSales(0);
        product.setStatus("ON_SALE");
        product.setSoldOut(0);
        // 新商品排在本店最后，不抢种子商品的顺序
        product.setSort(productMapper.selectMaxSort(shopId) + 1);
        productMapper.insert(product);

        List<SpecGroupVO> specGroups = saveSpecGroups(product.getId(), request.getSpecGroups());

        return AdminProductVO.builder()
                .productId(String.valueOf(product.getId()))
                .categoryId(String.valueOf(categoryId))
                .categoryName(category.getName())
                .name(product.getName())
                .imageUrl(product.getImageUrl())
                .description(product.getDescription())
                .price(product.getPrice())
                .priceFrom(product.getPriceFrom() == 1)
                .monthSales(product.getMonthSales())
                .status(product.getStatus())
                .soldOut(false)
                .sort(product.getSort())
                .specGroups(specGroups)
                .build();
    }

    /**
     * 校验规格组参数
     */
    private void validateSpecGroups(List<SpecGroupParam> groups){
        if(groups == null || groups.isEmpty()){
            return;
        }
        Set<String> groupNames = new HashSet<>();
        for(SpecGroupParam group: groups){
            String type = group.getType();
            //MULTI表示多选
            if(!"SINGLE".equals(type)&&!"MULTI".equals(type)){
                throw new BizException(ErrorCode.PARAM_INVALID,"规格组类型只能是 SINGLE 或 MULTI");
            }
            if (!groupNames.add(group.getName().trim())) {
                throw new BizException(ErrorCode.PARAM_INVALID, "规格组名称重复：" + group.getName());
            }
            // 校验选项参数
            List<SpecOptionParam> options = group.getOptions();
            if (options == null || options.isEmpty()) {
                throw new BizException(ErrorCode.PARAM_INVALID, "规格组至少需要一个选项");
            }
            if ("SINGLE".equals(type) && options.size() < 2) {
                throw new BizException(ErrorCode.PARAM_INVALID, "单选规格组至少需要两个选项");
            }
            // 校验选项名称是否重复
            Set<String> optionNames = new HashSet<>();
            for (SpecOptionParam option : options) {
                if (!optionNames.add(option.getName().trim())) {
                    throw new BizException(ErrorCode.PARAM_INVALID, "选项名称重复：" + option.getName());
                }
            }
        }
    }
    /**
     * 保存规格组
     */
    private List<SpecGroupVO> saveSpecGroups(Long productId, List<SpecGroupParam> groups) {
        List<SpecGroupVO> result = new ArrayList<>();
        if (groups == null) {
            return result;
        }
        int groupSort = 1;
        for(SpecGroupParam groupParam:groups){
            boolean required = "SINGLE".equals(groupParam.getType());

            SpecGroup group = new SpecGroup();
            group.setProductId(productId);
            group.setName(groupParam.getName().trim());
            group.setType(groupParam.getType());
            // 不信任前端传的 required：单选恒为必选，多选恒为非必选
            group.setRequired(required ? 1 : 0);
            group.setSort(groupSort++);
            specMapper.insertGroup(group);

            List<SpecOptionVO> options = new ArrayList<>();
            int optionSort = 1;
            for(SpecOptionParam optionParam:groupParam.getOptions()){
                SpecOption option = new SpecOption();
                option.setGroupId(group.getId());
                option.setName(optionParam.getName().trim());
                // 加价（分）
                option.setPriceDelta(optionParam.getPriceDelta() == null ? 0 : optionParam.getPriceDelta());
                option.setSort(optionSort++);
                specMapper.insertOption(option);

                options.add(SpecOptionVO.builder()
                        .optionId(String.valueOf(option.getId()))
                        .name(option.getName())
                        .priceDelta(option.getPriceDelta())
                        .build());
            }
            result.add(SpecGroupVO.builder()
                    .groupId(String.valueOf(group.getId()))
                    .name(group.getName())
                    .type(group.getType())
                    .required(required)
                    .options(options)
                    .build());
        }
        return result;
    }


    /**
     * 更新商品
     */
    @Override
    public void update(Long shopId, Long productId, ProductSaveRequest request) {
        Product product = requireProduct(shopId,productId);

        Long categoryId = parseId(request.getCategoryId());
        if(shopCategoryMapper.selectByIdAndShop(shopId,categoryId) == null){
            throw new BizException(ErrorCode.PARAM_INVALID,"分类不存在或不属于本店");
        }

        // 校验规格组参数
        validateSpecGroups(request.getSpecGroups());

        // 保存规格组
        product.setCategoryId(categoryId);
        product.setName(request.getName().trim());
        product.setImageUrl(request.getImageUrl().trim());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        // specGroups == null：前端没传规格，保持原样；传 [] 才是清空
        if(request.getSpecGroups() != null){
            product.setPriceFrom(request.getSpecGroups().isEmpty()?0:1);
        }
        productMapper.update(product);

        if(request.getSpecGroups() != null){
            // 整组替换：先删旧选项、旧组，再按新请求重建
            specMapper.deleteOptionsByProductId(productId);
            specMapper.deleteGroupsByProductId(productId);
            saveSpecGroups(productId, request.getSpecGroups());
        }


    }

    /**
     * 校验商品是否存在
     */
    private Product requireProduct(Long shopId, Long productId) {
        Product product = productMapper.selectById(productId);
        if(product == null){
            throw new BizException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        if(!product.getShopId().equals(shopId)){
            throw new BizException(ErrorCode.FORBIDDEN);
        }
        return product;
    }

    /**
     * 更新商品状态
     */
    @Override
    public void updateStatus(Long shopId, Long productId, ProductStatusRequest request) {
        requireProduct(shopId,productId);
        productMapper.updateStatus(productId,request.getStatus());
    }

    /**
     * 更新商品是否售罄
     */
    @Override
    public void updateSoldOut(Long shopId, Long productId, SoldOutRequest request) {
        requireProduct(shopId,productId);
        productMapper.updateSoldOut(productId,Boolean.TRUE.equals(request.getSoldOut())?1:0);
    }

    /**
     * 删除商品
     */
    @Override
    public void delete(Long shopId, Long productId) {
        requireProduct(shopId,productId);
        if(productMapper.countOrderItems(productId) > 0){
            throw new BizException(ErrorCode.PRODUCT_HAS_ORDERS,"该商品存在历史订单，只能下架",
                    Map.of("hint", "该商品存在历史订单，只能下架"));
        }
        // 物理删除：先选项、再组、最后商品
        specMapper.deleteOptionsByProductId(productId);
        specMapper.deleteGroupsByProductId(productId);
        productMapper.deleteById(shopId,productId);
    }


}
