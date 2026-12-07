package com.baixiagu.takeout.merchant.controller;


import com.baixiagu.takeout.auth.UserContext;
import com.baixiagu.takeout.common.PageResult;
import com.baixiagu.takeout.common.Result;
import com.baixiagu.takeout.merchant.dto.AdminReviewQuery;
import com.baixiagu.takeout.merchant.dto.ReviewReplyRequest;
import com.baixiagu.takeout.merchant.service.AdminReviewService;
import com.baixiagu.takeout.merchant.vo.AdminReviewVO;
import com.baixiagu.takeout.merchant.vo.AiDraftVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/admin/reviews")
public class AdminReviewController {

    private final AdminReviewService adminReviewService;
    @GetMapping
    public Result<PageResult<AdminReviewVO>> page(AdminReviewQuery query) {
        return Result.ok(adminReviewService.page(shopId(),query));
    }

    @PostMapping("/{reviewId}/ai-draft")
    public Result<AiDraftVO> aiDraft(@PathVariable Long reviewId) {
        return Result.ok(adminReviewService.aiDraft(shopId(),reviewId));
    }

    @PostMapping("/{reviewId}/reply")
    public Result<Void> reply(@PathVariable Long reviewId, @RequestBody @Valid ReviewReplyRequest request) {
        adminReviewService.reply(shopId(),reviewId,request);
        return Result.ok();
    }

    private Long shopId() {
        return UserContext.require().shopId();
    }
}
