package com.baixiagu.takeout.merchant.controller;


import com.baixiagu.takeout.auth.UserContext;
import com.baixiagu.takeout.common.PageResult;
import com.baixiagu.takeout.common.Result;
import com.baixiagu.takeout.merchant.dto.AdminProductQuery;
import com.baixiagu.takeout.merchant.dto.ProductSaveRequest;
import com.baixiagu.takeout.merchant.dto.ProductStatusRequest;
import com.baixiagu.takeout.merchant.dto.SoldOutRequest;
import com.baixiagu.takeout.merchant.service.AdminProductService;
import com.baixiagu.takeout.merchant.vo.AdminProductVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/products")
@RequiredArgsConstructor
public class AdminProductController {

    private final AdminProductService adminProductService;

    private Long shopId(){
        return UserContext.require().shopId();
    }

    /**
     * 分页查询商品
     */
    @GetMapping
    public Result<PageResult<AdminProductVO>> page(AdminProductQuery query){
        return Result.ok(adminProductService.page(shopId(),query));
    }

    /**
     * 创建商品
     * @param request 商品创建请求
     * @return 创建的商品VO
     */
    @PostMapping
    public Result<AdminProductVO> create(@Valid @RequestBody ProductSaveRequest request){
        return Result.ok(adminProductService.create(shopId(), request));
    }

    /**
     * 更新商品
     * @param productId 商品ID
     * @param request 商品更新请求
     * @return 无
     */
    @PutMapping("/{productId}")
    public Result<Void> update(@PathVariable Long productId,@Valid @RequestBody ProductSaveRequest request){
        adminProductService.update(shopId(),productId,request);
        return Result.ok();
    }
    /**
     *
     * 更新商品状态
     * @param productId 商品ID
     * @param request 商品状态更新请求
     * @return 无
     */
    @PatchMapping("/{productId}/status")
    public Result<Void> updateStatus(@PathVariable Long productId, @RequestBody ProductStatusRequest request){
        adminProductService.updateStatus(shopId(),productId,request);
        return Result.ok();
    }

    /**
     * 更新商品是否售罄状态
     * @param productId 商品ID
     * @param request 商品是否售罄状态更新请求
     * @return 无
     */
    @PatchMapping("/{productId}/sold-out")
    public Result<Void> updateSoldOut(@PathVariable Long productId, @Valid @RequestBody SoldOutRequest request){
        adminProductService.updateSoldOut(shopId(),productId,request);
        return Result.ok();
    }

    @DeleteMapping("/{productId}")
    public Result<Void> delete(@PathVariable Long productId){
        adminProductService.delete(shopId(),productId);
        return Result.ok();
    }



}
