package com.baixiagu.takeout.product.service;

import com.baixiagu.takeout.common.PageResult;
import com.baixiagu.takeout.product.dto.ProductSearchQuery;
import com.baixiagu.takeout.product.vo.ProductSearchVO;
import com.baixiagu.takeout.product.vo.ProductVO;

/**
 * 商品业务接口
 */
public interface ProductService {

    ProductVO detail(Long productId);


    PageResult<ProductSearchVO> search(ProductSearchQuery query);
}
