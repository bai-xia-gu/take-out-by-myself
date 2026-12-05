package com.baixiagu.takeout.merchant.controller;


import com.baixiagu.takeout.auth.UserContext;
import com.baixiagu.takeout.common.PageResult;
import com.baixiagu.takeout.common.Result;
import com.baixiagu.takeout.merchant.dto.AdminRefundQuery;
import com.baixiagu.takeout.merchant.service.AdminRefundService;
import com.baixiagu.takeout.merchant.vo.AdminRefundVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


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
}
