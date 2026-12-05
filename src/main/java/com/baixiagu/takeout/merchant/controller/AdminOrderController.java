package com.baixiagu.takeout.merchant.controller;


import com.baixiagu.takeout.auth.UserContext;
import com.baixiagu.takeout.common.PageResult;
import com.baixiagu.takeout.common.Result;
import com.baixiagu.takeout.merchant.dto.AdminOrderQuery;
import com.baixiagu.takeout.merchant.dto.RejectRequest;
import com.baixiagu.takeout.merchant.service.AdminOrderService;
import com.baixiagu.takeout.merchant.vo.AdminOrderDetailVO;
import com.baixiagu.takeout.merchant.vo.AdminOrderVO;
import com.baixiagu.takeout.merchant.vo.OrderStatusVO;
import com.baixiagu.takeout.merchant.vo.RejectResultVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final AdminOrderService adminOrderService;

    private Long shopId(){
        return UserContext.require().shopId();
    }

    @GetMapping
    public Result<PageResult<AdminOrderVO>> page(AdminOrderQuery query){
        return Result.ok(adminOrderService.page(shopId(),query));
    }

    @GetMapping("/{orderId}")
    public Result<AdminOrderDetailVO> detail(@PathVariable String orderId){
        return Result.ok(adminOrderService.detail(shopId(),orderId));
    }

    @PostMapping("/{orderId}/accept")
    public Result<OrderStatusVO> accept(@PathVariable String orderId){
        return Result.ok(adminOrderService.accept(shopId(),orderId));
    }

    @PostMapping("/{orderId}/reject")
    public Result<RejectResultVO> reject(@PathVariable String orderId,
                                         @Valid @RequestBody RejectRequest request){
        return Result.ok(adminOrderService.reject(shopId(),orderId,request));
    }

    @PostMapping("/{orderId}/deliver")
    public Result<OrderStatusVO> deliver(@PathVariable String orderId){
        return Result.ok(adminOrderService.deliver(shopId(),orderId));
    }

    @PostMapping("/{orderId}/complete")
    public Result<OrderStatusVO> complete(@PathVariable String orderId){
        return Result.ok(adminOrderService.complete(shopId(),orderId));
    }
}
