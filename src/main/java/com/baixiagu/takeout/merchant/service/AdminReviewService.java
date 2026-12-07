package com.baixiagu.takeout.merchant.service;

import com.baixiagu.takeout.common.PageResult;
import com.baixiagu.takeout.merchant.dto.AdminReviewQuery;
import com.baixiagu.takeout.merchant.dto.ReviewReplyRequest;
import com.baixiagu.takeout.merchant.vo.AdminReviewVO;
import com.baixiagu.takeout.merchant.vo.AiDraftVO;
import jakarta.validation.Valid;

public interface AdminReviewService {
    PageResult<AdminReviewVO> page(Long shopId, AdminReviewQuery query);

    AiDraftVO aiDraft(Long shopId, Long reviewId);

    void reply(Long shopId, Long reviewId, @Valid ReviewReplyRequest request);
}
