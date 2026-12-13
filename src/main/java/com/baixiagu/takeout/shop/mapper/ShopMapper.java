package com.baixiagu.takeout.shop.mapper;

import com.baixiagu.takeout.product.vo.MenuCategoryVO;
import com.baixiagu.takeout.shop.vo.ShopVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * shop 表
 */
@Mapper
public interface ShopMapper {
    // 店长登录查询店铺信息
    ShopVO selectAdminShop(@Param("shopId") Long shopId);

    List<ShopVO> selectPage(@Param("keyword") String keyword,
                            @Param("categoryId") Long categoryId,
                            @Param("sort") String sort);

    ShopVO selectById(@Param("shopId") Long shopId);

    Integer selectCouponCount(@Param("shopId") Long shopId);

    List<MenuCategoryVO> selectMenuCategories(@Param("shopId") Long shopId);
}
