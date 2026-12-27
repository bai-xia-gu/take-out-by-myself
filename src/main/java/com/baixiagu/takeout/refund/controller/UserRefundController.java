package com.baixiagu.takeout.refund.controller;


import com.baixiagu.takeout.auth.UserContext;
import com.baixiagu.takeout.common.Result;
import com.baixiagu.takeout.refund.dto.ApplyRefundParams;
import com.baixiagu.takeout.refund.service.RefundService;
import com.baixiagu.takeout.refund.vo.RefundVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user/orders/{orderId}/refunds")
@RequiredArgsConstructor
public class UserRefundController {

    private final RefundService refundService;

    private Long userId(){
        return UserContext.require().id();
    }

    @PostMapping
    public Result<RefundVO> apply(@PathVariable String orderId,
                                  @Valid @RequestBody ApplyRefundParams params){
        return Result.ok(refundService.apply(userId(), orderId, params));
    }

    @GetMapping
    public Result<List<RefundVO>> list(@PathVariable String orderId){
        return Result.ok(refundService.list(userId(), orderId));
    }

}
