package com.baixiagu.takeout.cart.mapper;

import com.baixiagu.takeout.cart.dto.CartItemRow;
import com.baixiagu.takeout.cart.entity.CartItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * cart_item 表
 */
@Mapper
public interface CartMapper {
    List<CartItemRow> selectRowsByUser(@Param("userId") Long userId);

    Long selectShopIdByUser(@Param("userId") Long userId);

    int upsert(CartItem item);

    int deleteRow(@Param("cartItemId") Long cartItemId,
                  @Param("userId") Long userId);

    int updateQuantity(@Param("cartItemId") Long cartItemId,
                       @Param("userId") Long userId,
                       @Param("quantity") int quantity);

    void deleteByUser(@Param("userId") Long userId);

    void updateUnitPrice(@Param("cartItemId") Long cartItemId,
                         @Param("userId") Long userId,
                         @Param("unitPrice") int unitPrice);
}
