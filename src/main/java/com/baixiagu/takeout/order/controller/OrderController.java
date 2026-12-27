package com.baixiagu.takeout.order.controller;

import com.baixiagu.takeout.auth.UserContext;
import com.baixiagu.takeout.common.PageQuery;
import com.baixiagu.takeout.common.PageResult;
import com.baixiagu.takeout.common.Result;
import com.baixiagu.takeout.order.dto.CancelOrderParams;
import com.baixiagu.takeout.order.dto.OrderQuery;
import com.baixiagu.takeout.order.dto.PreviewOrderParams;
import com.baixiagu.takeout.order.dto.SubmitOrderParams;
import com.baixiagu.takeout.order.service.OrderService;
import com.baixiagu.takeout.order.vo.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 预览、提交、列表、详情、支付、取消
 */
@Tag(name = "订单")
@RestController
@RequestMapping("/user/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    private Long userId(){
        return UserContext.require().id();
    }

    @PostMapping("/preview")
    public Result<OrderPreviewVO> preview(@RequestBody(required = false)PreviewOrderParams params) {
        return Result.ok(orderService.preview(userId(), params));
    }

    @PostMapping
    public Result<SubmitOrderResultVO> submit(@Valid @RequestBody SubmitOrderParams params) {
        return Result.ok(orderService.submit(userId(), params));
    }

    @GetMapping
    public Result<PageResult<OrderBriefVO>> page(OrderQuery query) {
        return Result.ok(orderService.page(userId(), query));
    }

    @GetMapping("/{orderId}")
    public Result<OrderVO> detail(@PathVariable String orderId) {
        return Result.ok(orderService.detail(userId(), orderId));
    }

    @PostMapping("/{orderId}/pay")
    public Result<PayResultVO> pay(@PathVariable String orderId) {
        return Result.ok(orderService.pay(userId(), orderId));
    }

    @PostMapping("/{orderId}/cancel")
    public Result<CancelResultVO> cancel(@PathVariable String orderId, @RequestBody(required = false)CancelOrderParams params) {
        return Result.ok(orderService.cancel(userId(), orderId, params));
    }

}
