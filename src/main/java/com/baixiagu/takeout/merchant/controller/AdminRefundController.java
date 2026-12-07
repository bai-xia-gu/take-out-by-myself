package com.baixiagu.takeout.merchant.controller;


import com.baixiagu.takeout.auth.UserContext;
import com.baixiagu.takeout.common.PageResult;
import com.baixiagu.takeout.common.Result;
import com.baixiagu.takeout.merchant.dto.AdminRefundQuery;
import com.baixiagu.takeout.merchant.dto.RefundRejectRequest;
import com.baixiagu.takeout.merchant.service.AdminRefundService;
import com.baixiagu.takeout.merchant.vo.AdminRefundDetailVO;
import com.baixiagu.takeout.merchant.vo.AdminRefundVO;
import com.baixiagu.takeout.merchant.vo.RefundApproveVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;


@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/refunds")
public class AdminRefundController {

    private final AdminRefundService adminRefundService;

    private Long shopId() {
        return UserContext.require().shopId();
    }

    @GetMapping
    public Result<PageResult<AdminRefundVO>> page(AdminRefundQuery query) {
        return Result.ok(adminRefundService.page(shopId(), query));
    }

    @GetMapping("/{refundId}")
    public Result<AdminRefundDetailVO> detail(@PathVariable Long refundId) {
        return Result.ok(adminRefundService.detail(shopId(), refundId));
    }

    @PostMapping("/{refundId}/approve")
    public Result<RefundApproveVO> approve(@PathVariable Long refundId) {
        return Result.ok(adminRefundService.approve(shopId(), refundId));
    }

    @PostMapping("/{refundId}/reject")
    public Result<Void> reject(@PathVariable Long refundId,
                                          @Valid @RequestBody RefundRejectRequest request) {
        adminRefundService.reject(shopId(), refundId, request);
        return Result.ok();
    }
}
