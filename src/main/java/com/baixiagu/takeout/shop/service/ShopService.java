package com.baixiagu.takeout.shop.service;

import com.baixiagu.takeout.common.PageResult;
import com.baixiagu.takeout.product.vo.MenuVO;
import com.baixiagu.takeout.shop.dto.ShopQuery;
import com.baixiagu.takeout.shop.vo.ShopVO;

/**
 * 店铺业务接口
 */
public interface ShopService {

    PageResult<ShopVO> page(ShopQuery query);

    ShopVO detail(Long shopId);

    MenuVO menu(Long shopId);

    // TODO 声明方法
}
