package com.baixiagu.takeout.merchant.service;

import com.baixiagu.takeout.common.PageResult;
import com.baixiagu.takeout.merchant.dto.AdminProductQuery;
import com.baixiagu.takeout.merchant.dto.ProductSaveRequest;
import com.baixiagu.takeout.merchant.dto.ProductStatusRequest;
import com.baixiagu.takeout.merchant.dto.SoldOutRequest;
import com.baixiagu.takeout.merchant.vo.AdminProductVO;
import jakarta.validation.Valid;

public interface AdminProductService {

    PageResult<AdminProductVO> page(Long shopId, AdminProductQuery query);

    AdminProductVO create(Long aLong, @Valid ProductSaveRequest request);

    void update(Long shopId, Long productId, @Valid ProductSaveRequest request);

    void updateStatus(Long shopId, Long productId, ProductStatusRequest request);

    void updateSoldOut(Long aLong, Long productId, @Valid SoldOutRequest request);

    void delete(Long aLong, Long productId);
}
