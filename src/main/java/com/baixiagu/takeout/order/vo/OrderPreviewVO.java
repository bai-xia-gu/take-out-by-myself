package com.baixiagu.takeout.order.vo;

import com.baixiagu.takeout.address.vo.AddressVO;
import com.baixiagu.takeout.cart.vo.CartItemVO;
import com.baixiagu.takeout.shop.vo.ShopVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单预览返回
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderPreviewVO {

    private ShopVO shop;
    private List<CartItemVO> items;
    private int itemsTotal;
    private int deliveryFee;
    private int couponDiscount;
    private int payableAmount;
    private int minOrderGap;
    private AddressVO address;
    private List<PreviewCouponVO> coupons;
    private List<PreviewBlockerVO> blockers;
    private LocalDateTime serverTime;
}
