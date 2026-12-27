package com.baixiagu.takeout.order.service.impl;

import com.baixiagu.takeout.address.entity.Address;
import com.baixiagu.takeout.address.mapper.AddressMapper;
import com.baixiagu.takeout.address.vo.AddressVO;
import com.baixiagu.takeout.cart.dto.CartItemRow;
import com.baixiagu.takeout.cart.mapper.CartMapper;
import com.baixiagu.takeout.cart.vo.CartItemVO;
import com.baixiagu.takeout.common.BizException;
import com.baixiagu.takeout.common.ErrorCode;
import com.baixiagu.takeout.common.PageResult;
import com.baixiagu.takeout.coupon.dto.UserCouponRow;
import com.baixiagu.takeout.coupon.mapper.UserCouponMapper;
import com.baixiagu.takeout.merchant.dto.AdminSpecRow;
import com.baixiagu.takeout.order.dto.*;
import com.baixiagu.takeout.order.entity.Order;
import com.baixiagu.takeout.order.entity.OrderItem;
import com.baixiagu.takeout.order.entity.OrderStatusLog;
import com.baixiagu.takeout.order.enums.OrderStatus;
import com.baixiagu.takeout.order.mapper.OrderItemMapper;
import com.baixiagu.takeout.order.mapper.OrderMapper;
import com.baixiagu.takeout.order.mapper.OrderStatusLogMapper;
import com.baixiagu.takeout.order.service.OrderService;
import com.baixiagu.takeout.order.vo.*;
import com.baixiagu.takeout.product.entity.Product;
import com.baixiagu.takeout.product.mapper.ProductMapper;
import com.baixiagu.takeout.product.mapper.SpecMapper;
import com.baixiagu.takeout.refund.entity.Refund;
import com.baixiagu.takeout.refund.mapper.RefundMapper;
import com.baixiagu.takeout.review.mapper.ReviewMapper;
import com.baixiagu.takeout.shop.mapper.ShopMapper;
import com.baixiagu.takeout.shop.vo.ShopVO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * 订单业务实现，含状态机与幂等
 */
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final OrderStatusLogMapper orderStatusLogMapper;
    private final RefundMapper refundMapper;
    private final ReviewMapper reviewMapper;
    private final CartMapper cartMapper;
    private final ProductMapper productMapper;
    private final SpecMapper specMapper;
    private final ShopMapper shopMapper;
    private final AddressMapper addressMapper;
    private final UserCouponMapper userCouponMapper;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderPreviewVO preview(Long userId, PreviewOrderParams params) {
        List<CartItemRow> rows = cartMapper.selectRowsByUser(userId);
        if(rows.isEmpty()){
            throw new BizException(ErrorCode.PARAM_INVALID, "购物车为空");
        }
        CartItemRow head = rows.get(0);
        Long shopId = head.getShopId();
        ShopVO shop = shopMapper.selectById(shopId);
        if (shop == null) {
            throw new BizException(ErrorCode.SHOP_NOT_FOUND);
        }

        // 实时重算 + 回写购物车单价
        List<PricedRow>priced = priceRows(rows);
        for(PricedRow line :priced) {
            if (line.unitPrice() != line.row().getUnitPrice()) {
                cartMapper.updateUnitPrice(line.row().getCartItemId(), userId, line.unitPrice());
            }
        }
        List<CartItemVO> items = priced.stream().map(this::toCartItemVO).toList();
        int itemsTotal = priced.stream().mapToInt(PricedRow::subtotal).sum();

        List<PreviewBlockerVO> blockers = new ArrayList<>();

        // ① 店铺营业状态
        if(!"OPEN".equals(shop.getBusinessStatus())){
            blockers.add(blocker(ErrorCode.SHOP_CLOSED, shopClosedHint(shop)));
        }
        // ② 起送价
        int minOrderGap = Math.max(0, shop.getMinOrderAmount() - itemsTotal);
        if (minOrderGap > 0) {
            blockers.add(blocker(ErrorCode.BELOW_MIN_ORDER,
                    String.format("还差 ¥%.2f 起送", minOrderGap / 100.0)));
        }
        // ③ 商品下架 / 售罄
        for(PricedRow line : priced){
            if (line.product() == null || !"ON_SALE".equals(line.product().getStatus())) {
                blockers.add(blocker(ErrorCode.PRODUCT_OFF_SHELF,
                        "「" + line.row().getName() + "」已下架，请移除后重试"));
            } else if (line.product().getSoldOut() == 1) {
                blockers.add(blocker(ErrorCode.PRODUCT_SOLD_OUT,
                        "「" + line.row().getName() + "」已售罄，请移除后重试"));
            }
        }

        // ④ 地址
        Address address = resolveAddress(userId, params==null?null:params.getAddressId());
        if(address == null){
            blockers.add(blocker(ErrorCode.ADDRESS_INVALID, "请选择收货地址"));
        }

        // ⑤ 券：本店未使用的券都返回，可用与不可用都带原因
        List<PreviewCouponVO> coupons = buildCoupons(userId, shopId,itemsTotal);
        int couponDiscount = 0;
        // ⑥ 选券
        String selectedCouponId = params == null ? null : params.getCouponId();
        if(selectedCouponId != null && !selectedCouponId.isBlank()){
            // ⑥-1 校验券是否存在
            PreviewCouponVO chosen = coupons.stream()
                            .filter(c->c.getCouponId().equals(selectedCouponId.trim()))
                    .findFirst()
                    .orElse(null);
            // ⑥-2 校验券是否可用
            if(chosen == null || !chosen.isAvailable()){
                blockers.add(blocker(ErrorCode.COUPON_UNAVAILABLE, "该券不满足使用条件"));
            }else{
                couponDiscount = Math.min(chosen.getAmount(), itemsTotal);
            }

        }

        int deliveryFee = shop.getDeliveryFee();
        int payableAmount = Math.max(0, itemsTotal + deliveryFee - couponDiscount);


        return OrderPreviewVO.builder()
                .shop(shop)
                .items(items)
                .itemsTotal(itemsTotal)
                .deliveryFee(deliveryFee)
                .couponDiscount(couponDiscount)
                .payableAmount(payableAmount)
                .minOrderGap(minOrderGap)
                .address(toAddressVO(address))
                .coupons(coupons)
                .blockers(blockers)
                .serverTime(LocalDateTime.now())
                .build();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public SubmitOrderResultVO submit(Long userId, SubmitOrderParams params) {
        String requestId = params.getRequestId().trim();
        String remark = trimToNull(params.getRemark());
        if(remark != null && remark.length() > 50){
            throw new BizException(ErrorCode.REMARK_TOO_LONG, "备注最多 50 个字");
        }

        // ① 幂等：同一个 requestId 已经下过单，直接返回那一单
        Order existing = orderMapper.selectByRequestId(requestId);
        if(existing != null){
            if (!existing.getUserId().equals(userId)) {
                throw new BizException(ErrorCode.PARAM_INVALID, "requestId 已被占用");
            }
            return submitResult(existing);
        }

        // ② 取购物车并做第二次校验（不复用预览结果：预览到提交之间可能过了几分钟）
        List<CartItemRow> rows = cartMapper.selectRowsByUser(userId);
        if(rows.isEmpty()){
            throw new BizException(ErrorCode.PARAM_INVALID, "购物车为空");
        }
        Long shopId = rows.get(0).getShopId();
        ShopVO shop = shopMapper.selectById(shopId);
        if (shop == null) {
            throw new BizException(ErrorCode.SHOP_NOT_FOUND);
        }
        if (!"OPEN".equals(shop.getBusinessStatus())) {
            throw new BizException(ErrorCode.SHOP_CLOSED, shopClosedHint(shop));
        }

        List<PricedRow>priced = priceRows(rows); // 计算价格
        for(PricedRow line : priced){
            if(line.product() == null || !"ON_SALE".equals(line.product().getStatus())){
                throw new BizException(ErrorCode.PRODUCT_OFF_SHELF,
                        "「" + line.row().getName() + "」已下架，请移除后重试");
            }
            if(line.product().getSoldOut() == 1){
                throw new BizException(ErrorCode.PRODUCT_SOLD_OUT,
                        "「" + line.row().getName() + "」已售罄，请移除后重试");
            }
        }
        int itemsTotal = priced.stream().mapToInt(PricedRow::subtotal).sum();
        if(itemsTotal < shop.getMinOrderAmount()){
            throw new BizException(ErrorCode.BELOW_MIN_ORDER,
                    String.format("还差 ¥%.2f 起送", (shop.getMinOrderAmount() - itemsTotal) / 100.0));
        }

        // ③ 预览后改价：实时价 != 购物车记录的单价 → 42212，让用户重新预览确认
        if(priced.stream().anyMatch(line->line.unitPrice() != line.row().getUnitPrice())){
            throw new BizException(ErrorCode.QUOTE_STALE, "商品价格已变化，请重新结算");
        }
        // ④ 地址必须属于当前用户
        Address address = addressMapper.selectByIdAndUser(parseId(params.getAddressId()), userId);
        if(address == null){
            throw new BizException(ErrorCode.ADDRESS_INVALID, "请选择收货地址");
        }
        // ⑤ 券：不传不用；传了必须属于本人、本店、未使用、未过期、满足门槛
        UserCouponRow coupon = null;
        int discount = 0;
        Long userCouponId = parseIdOrNull(params.getCouponId());
        if (userCouponId != null) {
            coupon = userCouponMapper.selectUsableById(userCouponId, userId, shopId);
            if (coupon == null
                    || (coupon.getExpireAt() != null && coupon.getExpireAt().isBefore(LocalDateTime.now()))
                    || itemsTotal < coupon.getThreshold()) {
                throw new BizException(ErrorCode.COUPON_UNAVAILABLE);
            }
            discount = Math.min(coupon.getAmount(), itemsTotal);
        }
        int payableAmount = Math.max(0, itemsTotal + shop.getDeliveryFee() - discount);
        LocalDateTime now = LocalDateTime.now();

        // ⑥ 写订单主表
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setShopId(shopId);
        order.setStatus(OrderStatus.PENDING_PAYMENT.name());
        order.setItemsTotal(itemsTotal);
        order.setDeliveryFee(shop.getDeliveryFee());
        order.setUserCouponId(userCouponId);
        order.setCouponName(coupon == null ? null : coupon.getName());
        order.setDiscountAmount(discount);
        order.setPayableAmount(payableAmount);
        order.setReceiverName(address.getReceiverName());
        order.setReceiverPhone(address.getPhone());
        order.setReceiverDetail(address.getDetail());
        order.setRemark(remark);
        order.setRequestId(requestId);
        order.setExpiresAt(now.plusMinutes(15));
        try {
            orderMapper.insert(order);
        }catch (DuplicateKeyException e){
            // 并发双击：唯一键 uk_request 拦下了第二单，返回先到的那一单
            Order created = orderMapper.selectByRequestId(requestId);
            if(created != null && created.getUserId().equals(userId)){
                return submitResult(created);
            }
            throw new BizException(ErrorCode.STATE_CONFLICT, "订单提交冲突，请重试");
        }

        // ⑦ 写商品快照明细
        for (PricedRow line : priced) {
            OrderItem item = new OrderItem();
            item.setOrderId(order.getId());
            item.setProductId(line.row().getProductId());
            item.setName(line.row().getName());
            item.setImageUrl(line.row().getImageUrl());
            item.setSpecText(specTextOf(line.row().getSpecSnapshot()));
            item.setSpecSnapshot(line.row().getSpecSnapshot());
            item.setUnitPrice(line.unitPrice());
            item.setQuantity(line.row().getQuantity());
            item.setSubtotal(line.subtotal());
            orderItemMapper.insert(item);
        }

        // ⑧ 占用券（条件更新：只有 UNUSED 且未过期的券能被占）
        if(userCouponId != null){
            int used = userCouponMapper.markUsed(userCouponId, userId,order.getId());
            if (used == 0) {
                throw new BizException(ErrorCode.COUPON_UNAVAILABLE, "优惠券已被占用");
            }
        }

        // ⑨ 时间轴 + 清空购物车
        addTimeline(order.getId(), OrderStatus.PENDING_PAYMENT);
        cartMapper.deleteByUser(userId);

        return submitResult(order);

    }

    @Override
    public PageResult<OrderBriefVO> page(Long userId, OrderQuery query) {
        query.normalize();
        String tab = normalizeTab(query.getTab());
        PageHelper.startPage(query.getPage(), query.getSize());
        List<OrderRow> rows = orderMapper.selectUserPage(userId,tab);
        PageInfo<OrderRow> pageInfo = new PageInfo<>(rows);

        List<Long>orderIds = rows.stream().map(OrderRow::getOrderPk).toList();
        Map<Long,List<OrderItemBriefRow>> itemByOrder = orderIds.isEmpty()
                ? Map.of()
                : orderItemMapper.selectBriefByOrderIds(orderIds).stream()
                .collect(Collectors.groupingBy(OrderItemBriefRow::getOrderPk,
                        LinkedHashMap::new, Collectors.toList()));
        List<OrderBriefVO>list = new ArrayList<>();
        for(OrderRow row : rows){
            List<OrderItemBriefRow> items = itemByOrder.getOrDefault(row.getOrderPk(),List.of());
            boolean reviewed = row.getReviewedCount() > 0; // 是否已审核
            boolean pendingRefund = "PENDING_REVIEW".equals(row.getRefundStatus()); // 是否待审核退款
            boolean refundedFull = row.getPayableAmount() > 0  // 是否已全退款
                    && row.getRefundedAmount() >= row.getPayableAmount(); //
            list.add(OrderBriefVO.builder()
                    .orderId(row.getOrderId())
                    .shopId(String.valueOf(row.getShopId()))
                    .shopName(row.getShopName())
                    .status(row.getStatus())
                    .statusText(OrderStatus.textOf(row.getStatus()))
                    .itemsBrief(items.stream().limit(2)
                            .map(i -> OrderItemBriefVO.builder()
                                    .name(i.getName())
                                    .imageUrl(i.getImageUrl())
                                    .quantity(i.getQuantity())
                                    .build())
                            .toList())
                    .itemCount(items.size())
                    .payableAmount(row.getPayableAmount())
                    .refund(row.getRefundId() == null ? null : RefundBriefVO.builder()
                            .refundId(String.valueOf(row.getRefundId()))
                            .amount(row.getRefundAmount() == null ? 0 : row.getRefundAmount())
                            .status(row.getRefundStatus())
                            .build())
                    .reviewed(reviewed)
                    .actions(actionsOf(row.getStatus(), reviewed, pendingRefund, refundedFull)) // 操作按钮
                    .createdAt(row.getCreatedAt())
                    .build());
        }
        PageResult<OrderBriefVO> result = new PageResult<>();
        result.setPage(query.getPage());
        result.setSize(query.getSize());
        result.setTotal(pageInfo.getTotal());
        result.setList(list);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PayResultVO pay(Long userId, String orderId) {
        Order order = requireOwnedOrder(userId, orderId);
        int affected = orderMapper.pay(order.getId(),userId);
        if (affected == 0) {
            // 已被支付 / 已取消 / 状态已变
            throw new BizException(ErrorCode.STATE_CONFLICT);
        }
        addTimeline(order.getId(), OrderStatus.PENDING_ACCEPT);
        Order paid = orderMapper.selectById(order.getId());
        return PayResultVO.builder()
                .orderId(paid.getOrderNo())
                .status(paid.getStatus())
                .statusText(OrderStatus.textOf(paid.getStatus()))
                .paidAt(paid.getPaidAt())
                .build();
    }

    @Override
    public OrderVO detail(Long userId, String orderId) {
        Order order = requireOwnedOrder(userId, orderId);
        ShopVO shop = shopMapper.selectById(order.getShopId());
        List<RefundBriefVO>refunds = refundMapper.selectBriefByOrderId(order.getId()); // 退款记录
        RefundBriefVO latestRefund = refunds.isEmpty() ? null : refunds.get(refunds.size() - 1); // 最新退款记录
        boolean reviewed = reviewMapper.countByOrderId(order.getId()) > 0; // 是否已审核
        boolean pendingRefund = latestRefund != null && "PENDING_REVIEW".equals(latestRefund.getStatus()); // 是否待审核退款
        boolean refundedFull = order.getPayableAmount() > 0  // 是否已全退款
                && order.getRefundedAmount() >= order.getPayableAmount(); // 是否已全退款

        return OrderVO.builder()
                .orderId(order.getOrderNo())
                .shopId(String.valueOf(order.getShopId()))
                .shopName(shop == null ? "" : shop.getName())
                .status(order.getStatus())
                .statusText(OrderStatus.textOf(order.getStatus()))
                .items(orderItemMapper.selectByOrderId(order.getId()))
                .itemsTotal(order.getItemsTotal())
                .deliveryFee(order.getDeliveryFee())
                .couponId(order.getUserCouponId() == null ? null : String.valueOf(order.getUserCouponId()))
                .couponName(order.getCouponName())
                .discountAmount(order.getDiscountAmount())
                .payableAmount(order.getPayableAmount())
                .refundedAmount(order.getRefundedAmount())
                .address(OrderAddressVO.builder()
                        .receiverName(order.getReceiverName())
                        .phone(order.getReceiverPhone())
                        .detail(order.getReceiverDetail())
                        .build())
                .remark(order.getRemark())
                .createdAt(order.getCreatedAt())
                .paidAt(order.getPaidAt())
                .expiresAt(order.getExpiresAt())
                .serverTime(LocalDateTime.now())
                .cancelReason(order.getCancelReason())
                .timeline(orderStatusLogMapper.selectByOrderId(order.getId()))
                .refund(latestRefund)
                .reviewed(reviewed)
                .actions(actionsOf(order.getStatus(), reviewed, pendingRefund, refundedFull))
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CancelResultVO cancel(Long userId, String orderId, CancelOrderParams params) {
        Order order = requireOwnedOrder(userId, orderId);
        String reason = params == null || params.getReason() == null || params.getReason().isBlank()
                ? "用户主动取消"
                : params.getReason().trim();

        if(OrderStatus.PENDING_PAYMENT.name().equals(order.getStatus())){
            int affected = orderMapper.cancelUnpaid(order.getId(),userId,reason);
            if(affected == 0){
                throw new BizException(ErrorCode.STATE_CONFLICT);
            }
            restoreCoupon(order);
            addTimeline(order.getId(), OrderStatus.CANCELLED);
            return CancelResultVO.builder()
                    .orderId(order.getOrderNo())
                    .status(OrderStatus.CANCELLED.name())
                    .build();
        }

        if(OrderStatus.PENDING_ACCEPT.name().equals(order.getStatus())) {
            int affected = orderMapper.cancelPaid(order.getId(),userId,reason);
            if (affected == 0) {
                throw new BizException(ErrorCode.STATE_CONFLICT);
            }
            Refund refund = new Refund();
            refund.setOrderId(order.getId());
            refund.setUserId(userId);
            refund.setShopId(order.getShopId());
            refund.setAmount(order.getPayableAmount());
            refund.setReason("用户取消订单：" + reason);
            refund.setStatus("REFUNDED");
            refund.setHandledAt(LocalDateTime.now());
            refundMapper.insert(refund);
            restoreCoupon(order);
            addTimeline(order.getId(), OrderStatus.CANCELLED);
            return CancelResultVO.builder()
                    .orderId(order.getOrderNo())
                    .status(OrderStatus.CANCELLED.name())
                    .refundId(String.valueOf(refund.getId()))
                    .build();
        }
        // 制作中 / 派送中 / 已完成 / 已取消 都不允许用户直接取消
        throw new BizException(ErrorCode.STATE_CONFLICT, "当前状态不可取消");
    }

    private void restoreCoupon(Order order) {
        if(order.getUserCouponId() != null){
            // restore 里已经有 status='USED' and expire_at > now() 的条件，过期券不会退成可用
            userCouponMapper.restore(order.getUserCouponId());
        }
    }

    private Order requireOwnedOrder(Long userId, String orderNo) {
        Order order = orderMapper.selectByOrderNo(orderNo);
        if(order == null){
            throw new BizException(ErrorCode.ORDER_NOT_FOUND);
        }
        if (!order.getUserId().equals(userId)) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }
        return order;
    }

    private String normalizeTab(String tab) {
        if(tab == null || tab.isBlank()){
            return "ALL";
        }
        if(!Set.of("ALL", "TO_REVIEW", "AFTER_SALE").contains(tab)){
            throw new BizException(ErrorCode.PARAM_INVALID, "tab 只能是 ALL、TO_REVIEW、AFTER_SALE");
        }
        return tab.toUpperCase();
    }

    /** 前端按钮由服务端决定，避免前后端各写一套状态判断 */
    private List<String>actionsOf(String status, boolean reviewed,
                                  boolean pendingRefund, boolean refundedFull) {
        List<String> actions = new ArrayList<>();
        switch (status) {
            case "PENDING_PAYMENT" -> {
                actions.add("PAY");
                actions.add("CANCEL");
            }
            case "PENDING_ACCEPT" -> actions.add("CANCEL");
            case "COMPLETED" -> {
                if (!pendingRefund && !refundedFull) {
                    actions.add("REFUND");
                }
                if (!reviewed) {
                    actions.add("REVIEW");
                }
            }
            default -> {
                // PREPARING / DELIVERING / CANCELLED 没有用户操作
            }
        }
        actions.add("DETAIL"); //
        return actions;
    }

    private void addTimeline(Long orderId, OrderStatus status) {
        OrderStatusLog log = new OrderStatusLog();
        log.setOrderId(orderId);
        log.setStatus(status.name());
        log.setStatusText(status.getText());
        orderStatusLogMapper.insert(log);
    }

    private String generateOrderNo() {
        String base = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int rand = ThreadLocalRandom.current().nextInt(1000, 10000);
        return base + rand;
    }

    /**
     * 解析 Long 类型的 ID，若为空则返回 null
     */
    private Long parseId(String value) {
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException e) {
            throw new BizException(ErrorCode.PARAM_INVALID, "ID 格式不正确");
        }
    }

    private SubmitOrderResultVO submitResult(Order order){
        return SubmitOrderResultVO.builder()
                .orderId(order.getOrderNo())
                .status(order.getStatus())
                .payableAmount(order.getPayableAmount())
                .expiresAt(order.getExpiresAt())
                .serverTime(LocalDateTime.now())
                .build();
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    /* ---------- 共享的算价与转换 ---------- */
    private record PricedRow(CartItemRow row, Product product, int unitPrice) {
        int subtotal(){// 计算小计
            return unitPrice * row.getQuantity();
        }
        boolean Valid(){// 校验是否有效
            return product != null
                    && "ON_SALE".equals(product.getStatus())
                    && product.getSoldOut() != 1;
        }
    }

    private List<PricedRow> priceRows(List<CartItemRow> rows){
        List<Long> productIds = rows.stream().map(CartItemRow::getProductId).toList();
        List<AdminSpecRow> specRows = specMapper.selectRowsByProductIds(productIds);
        Map<Long,List<AdminSpecRow>> specsByProduct = specRows.stream()
                .filter(r->r.getOptionId() != null)
                .collect(Collectors.groupingBy(AdminSpecRow::getProductId));
        List<PricedRow> result = new ArrayList<>();
        for(CartItemRow row : rows){
            Product product = productMapper.selectById(row.getProductId());
            int unitPrice = product == null ? row.getUnitPrice() : product.getPrice();
            for(AdminSpecRow spec : specsByProduct.getOrDefault(row.getProductId(), List.of())){
                if(optionIdsOf(row.getSpecSnapshot()).contains(spec.getOptionId())){
                    unitPrice += spec.getPriceDelta() == null ? 0 : spec.getPriceDelta();
                }
            }
            result.add(new PricedRow(row, product, unitPrice));
        }
        return result;
    }

    /** 从购物车快照里取出选了哪些选项：{"items":[{"optionId":"3001"}],"text":"微辣"} */
    private List<Long> optionIdsOf(String specSnapshot){
        if(specSnapshot == null || specSnapshot.isBlank()){
            return List.of();
        }
        try{
            List<Long> ids = new ArrayList<>();
            //objectMapper.readTree(specSnapshot).path("items") 提取 items 数组
            for(JsonNode node : objectMapper.readTree(specSnapshot).path("items")){
                ids.add(Long.valueOf(node.path("optionId").asText()));
            }
            return ids;
        }catch (Exception e){
            throw new BizException(ErrorCode.INTERNAL_ERROR, "规格快照损坏");
        }
    }

    private String specTextOf(String rawSnapshot){
        if(rawSnapshot == null || rawSnapshot.isBlank()){
            return "";
        }
        try{
            return objectMapper.readTree(rawSnapshot).path("text").asText("");
        }catch (Exception e){
            return "";
        }
    }

    // 购物车项转换为购物车项VO
    private CartItemVO toCartItemVO(PricedRow line){
        return CartItemVO.builder()
                .cartItemId(String.valueOf(line.row().getCartItemId()))
                .productId(String.valueOf(line.row().getProductId()))
                .name(line.row().getName())
                .imageUrl(line.row().getImageUrl())
                .specText(specTextOf(line.row().getSpecSnapshot()))
                .unitPrice(line.unitPrice())
                .quantity(line.row().getQuantity())
                .subtotal(line.subtotal())
                .invalid(!line.Valid())
                .build();
    }

    // 校验阻塞器
    private PreviewBlockerVO blocker(ErrorCode code, String hint) {
        return PreviewBlockerVO.builder().code(code.getCode()).hint(hint).build();
    }

    // 店铺营业状态提示
    private String shopClosedHint(ShopVO shop){
        return shop.getNextOpenTime()==null
                ? "店铺休息中"
                : "店铺休息中，" + shop.getNextOpenTime() + " 开始营业";
    }

    // 解析 Long 类型的 ID，若为空则返回 null 与 parseId 不同于若为空则抛出异常
    private Long parseIdOrNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Long.valueOf(value.trim());
        } catch (NumberFormatException e) {
            throw new BizException(ErrorCode.PARAM_INVALID, "ID 格式不正确");
        }
    }

    private Address resolveAddress(Long userId, String addressId) {
        Long id = parseIdOrNull(addressId);
        if (id != null) {
            return addressMapper.selectByIdAndUser(id, userId);
        }
        return addressMapper.selectDefaultByUser(userId);
    }

    private List<PreviewCouponVO> buildCoupons(Long userId, Long shopId, int itemsTotal){
        List<PreviewCouponVO> result = new ArrayList<>();
        for(UserCouponRow row : userCouponMapper.selectByUserAndShop(userId, shopId)){
            boolean expired = row.getExpireAt() != null && row.getExpireAt().isBefore(LocalDateTime.now());
            boolean enough = itemsTotal >= row.getThreshold();
            String reason = expired
                    ? "已过期"
                    : (!enough ? String.format("满 ¥%.2f 可用", row.getThreshold() / 100.0) : null); // 不满
            // 可用优惠券
            result.add(PreviewCouponVO.builder()
                    .couponId(String.valueOf(row.getUserCouponId()))
                    .name(row.getName())
                    .amount(row.getAmount())
                    .threshold(row.getThreshold())
                    .available(reason == null)
                    .unavailableReason(reason)
                    .build());
        }
        return result;
    }

    private AddressVO toAddressVO(Address address){
        if(address == null){
            return null;
        }
        return AddressVO.builder()
                .addressId(String.valueOf(address.getId()))
                .receiverName(address.getReceiverName())
                .phone(address.getPhone())
                .detail(address.getDetail())
                .isDefault(Integer.valueOf(1).equals(address.getIsDefault()))
                .build();
    }

}
