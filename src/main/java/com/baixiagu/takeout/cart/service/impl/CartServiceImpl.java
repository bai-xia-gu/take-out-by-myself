package com.baixiagu.takeout.cart.service.impl;

import com.baixiagu.takeout.cart.dto.*;
import com.baixiagu.takeout.cart.entity.CartItem;
import com.baixiagu.takeout.cart.mapper.CartMapper;
import com.baixiagu.takeout.cart.service.CartService;
import com.baixiagu.takeout.cart.vo.CartItemVO;
import com.baixiagu.takeout.cart.vo.CartVO;
import com.baixiagu.takeout.common.BizException;
import com.baixiagu.takeout.common.ErrorCode;
import com.baixiagu.takeout.merchant.dto.AdminSpecRow;
import com.baixiagu.takeout.product.entity.Product;
import com.baixiagu.takeout.product.mapper.ProductMapper;
import com.baixiagu.takeout.product.mapper.SpecMapper;
import com.baixiagu.takeout.shop.mapper.ShopMapper;
import com.baixiagu.takeout.shop.vo.ShopVO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 购物车业务实现
 */
@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {
    private final CartMapper cartMapper;
    private final ObjectMapper objectMapper;
    private final ProductMapper productMapper;
    private final ShopMapper shopMapper;
    private final SpecMapper specMapper;

    @Override
    public CartVO detail(Long userId) {
        List<CartItemRow> rows = cartMapper.selectRowsByUser(userId);
        if (rows.isEmpty()) {
            return CartVO.builder()
                    .items(List.of())
                    .itemsTotal(0)
                    .minOrderGap(0)
                    .available(false)
                    .build();
        }
        CartItemRow shop = rows.get(0); // 只取第一个店铺的信息
        List<CartItemVO> items = rows.stream().map(this::toItemVO).toList(); // 转换为 CartItemVO
        int itemsTotal = items.stream().mapToInt(CartItemVO::getSubtotal).sum(); // 计算总金额
        int gap = Math.max(0, shop.getMinOrderAmount() - itemsTotal); // 计算差值
        boolean available = "OPEN".equals(shop.getBusinessStatus())
                && gap == 0
                && items.stream().noneMatch(CartItemVO::isInvalid); // 检查是否有失效商品

        return CartVO.builder()
                .shopId(String.valueOf(shop.getShopId()))
                .shopName(shop.getShopName())
                .items(items)
                .itemsTotal(itemsTotal)
                .minOrderGap(gap)
                .available(available)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CartVO add(Long userId, AddCartParams params) {
        Long shopId = parseId(params.getShopId());
        Long productId = parseId(params.getProductId());
        addOne(userId, shopId, productId, params.getSelectedOptions(),params.getQuantity());
        return detail(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CartVO updateQuantity(Long userId, Long cartItemId, Integer quantity) {
        int affected = quantity == 0
                ? cartMapper.deleteRow(cartItemId,userId)
                : cartMapper.updateQuantity(cartItemId,userId,quantity);
        if(affected==0){
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        return detail(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CartVO remove(Long userId, Long cartItemId) {
        int affected = cartMapper.deleteRow(cartItemId,userId);
        return detail(userId);
    }

    @Override
    public void clear(Long userId) {
        cartMapper.deleteByUser(userId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public CartVO replace(Long userId, ReplaceCartParams params) {
        Long shopId = parseId(params.getShopId());
        cartMapper.deleteByUser(userId);
        for(CartItemParam item : params.getItems()){
            addOne(userId, shopId, parseId(item.getProductId()), item.getSelectedOptions(), item.getQuantity());
        }
        return detail(userId);
    }

    /** add 与 replace 共用的单行逻辑 */
    private void addOne(Long userId, Long shopId, Long productId,
                        List<SelectedOptionParam> selected, int quantity) {
        Product product = productMapper.selectById(productId);
        if(product == null||product.getDeleted()==1||!"ON_SALE".equals(product.getStatus())){
            throw new BizException(ErrorCode.PRODUCT_OFF_SHELF);
        }
        if (product.getSoldOut() == 1) {
            throw new BizException(ErrorCode.PRODUCT_SOLD_OUT);
        }
        if (!product.getShopId().equals(shopId)) {
            throw new BizException(ErrorCode.PARAM_INVALID, "商品不属于该店铺");
        }

        Long currentShopId = cartMapper.selectShopIdByUser(userId);
        if(currentShopId!=null&&!currentShopId.equals(shopId)){
            ShopVO other = shopMapper.selectById(currentShopId);
            Map<String,String> data = new HashMap<>();
            data.put("currentShopId", String.valueOf(currentShopId));
            data.put("currentShopName", other == null ? "" : other.getName());
            data.put("hint", "仅支持单店结算");
            throw new BizException(ErrorCode.CART_SHOP_CONFLICT, "购物车已有其他店铺商品", data);
        }

        PriceResult price = priceOf(product,selected);

        CartItem item = new CartItem();
        item.setUserId(userId);
        item.setShopId(shopId);
        item.setProductId(productId);
        item.setSpecKey(price.specKey());
        item.setSpecSnapshot(toJson(price.snapshot()));
        item.setUnitPrice(price.unitPrice());
        item.setQuantity(quantity);
        cartMapper.upsert(item);   // 唯一键命中就累加数量
    }

    private record SpecSnapshotItem(String groupId, String groupName,
                                    String optionId, String optionName, int priceDelta) {
    }

    private record SpecSnapshot(List<SpecSnapshotItem> items, String text) {
    }

    private record PriceResult(int unitPrice, String specKey, SpecSnapshot snapshot) {
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            // 快照序列化失败属于代码问题，不把 Jackson 异常抛给前端
            throw new BizException(ErrorCode.INTERNAL_ERROR, "规格快照序列化失败");
        }
    }

    private PriceResult priceOf(Product product, List<SelectedOptionParam> selected) {
        List<AdminSpecRow> rows = specMapper.selectRowsByProductIds(List.of(product.getId()));

        Map<Long, List<AdminSpecRow>> byGroup = rows.stream()
                .filter(r -> r.getOptionId() != null)
                .collect(Collectors.groupingBy(AdminSpecRow::getGroupId,
                        LinkedHashMap::new, Collectors.toList()));

        Map<Long, List<Long>> chosen = new HashMap<>();
        if (selected != null) {
            for (SelectedOptionParam param : selected) {
                List<Long> ids = param.getOptionIds() == null
                        ? List.of()
                        : param.getOptionIds().stream().map(this::parseId).toList();
                chosen.put(parseId(param.getGroupId()), ids);
            }
        }

        // 传了不存在的组
        if (!byGroup.keySet().containsAll(chosen.keySet())) {
            throw new BizException(ErrorCode.PARAM_INVALID, "规格组不属于该商品");
        }

        for (Map.Entry<Long, List<AdminSpecRow>> entry : byGroup.entrySet()) {
            AdminSpecRow head = entry.getValue().get(0);
            List<Long> ids = chosen.getOrDefault(entry.getKey(), List.of());
            boolean required = Boolean.TRUE.equals(head.getRequired());

            if ("SINGLE".equals(head.getType())) {
                if (required && ids.size() != 1) {
                    throw new BizException(ErrorCode.SPEC_REQUIRED);
                }
                if (ids.size() > 1) {
                    throw new BizException(ErrorCode.PARAM_INVALID, "单选规格只能选一个");
                }
            } else if (required && ids.isEmpty()) {
                throw new BizException(ErrorCode.SPEC_REQUIRED);
            }

            Set<Long> allowed = entry.getValue().stream()
                    .map(AdminSpecRow::getOptionId)
                    .collect(Collectors.toSet());
            if (!allowed.containsAll(ids)) {
                throw new BizException(ErrorCode.PARAM_INVALID, "规格选项不属于该商品");
            }
        }

        List<SpecSnapshotItem> items = new ArrayList<>();
        int unitPrice = product.getPrice();
        for (AdminSpecRow row : rows) {
            if (row.getOptionId() == null) {
                continue;
            }
            List<Long> ids = chosen.getOrDefault(row.getGroupId(), List.of());
            if (!ids.contains(row.getOptionId())) {
                continue;
            }
            int delta = row.getPriceDelta() == null ? 0 : row.getPriceDelta();
            unitPrice += delta;
            items.add(new SpecSnapshotItem(String.valueOf(row.getGroupId()), row.getGroupName(),
                    String.valueOf(row.getOptionId()), row.getOptionName(), delta));
        }

        // 数字升序，不能按字符串排：字符串会把 "10" 排在 "9" 前面，同款判定就错了
        String specKey = items.stream()
                .map(SpecSnapshotItem::optionId)
                .sorted(Comparator.comparingLong(Long::valueOf))
                .collect(Collectors.joining(","));
        String text = items.stream()
                .map(SpecSnapshotItem::optionName)
                .collect(Collectors.joining("+"));
        return new PriceResult(unitPrice, specKey, new SpecSnapshot(items, text));
    }





    private Long parseId(String value) {
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException e) {
            throw new BizException(ErrorCode.PARAM_INVALID, "ID 格式不正确");
        }
    }

    private CartItemVO toItemVO(CartItemRow row) {
        boolean invalid = row.getProductDeleted() == 1
                || !"ON_SALE".equals(row.getProductStatus())
                || row.getSoldOut() == 1;
        return CartItemVO.builder()
                .cartItemId(String.valueOf(row.getCartItemId()))
                .productId(String.valueOf(row.getProductId()))
                .name(row.getName())
                .imageUrl(row.getImageUrl())
                .specText(specTextOf(row.getSpecSnapshot()))
                .unitPrice(row.getUnitPrice())
                .quantity(row.getQuantity())
                .subtotal(row.getUnitPrice() * row.getQuantity())
                .invalid(invalid)
                .build();

    }

    /** 快照里存了 {items:[...], text:"微辣+加藕片"}，展示只用 text */
    private String specTextOf(String rawSnapshot) {
        try {
            return objectMapper.readTree(rawSnapshot).path("text").asText("");
        } catch (Exception e) {
            // 快照坏了不能让整个购物车打不开，退化成空串
            return "";
        }
    }

}
