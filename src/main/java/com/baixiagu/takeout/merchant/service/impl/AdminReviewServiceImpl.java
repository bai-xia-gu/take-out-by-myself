package com.baixiagu.takeout.merchant.service.impl;

import com.baixiagu.takeout.common.BizException;
import com.baixiagu.takeout.common.ErrorCode;
import com.baixiagu.takeout.common.PageResult;
import com.baixiagu.takeout.merchant.dto.AdminReviewQuery;
import com.baixiagu.takeout.merchant.dto.ReviewReplyRequest;
import com.baixiagu.takeout.merchant.service.AdminReviewService;
import com.baixiagu.takeout.merchant.vo.AdminReviewVO;
import com.baixiagu.takeout.merchant.vo.AiDraftVO;
import com.baixiagu.takeout.review.ai.AiDraftProvider;
import com.baixiagu.takeout.review.entity.Review;
import com.baixiagu.takeout.review.mapper.ReviewMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;


@Service
@RequiredArgsConstructor
public class AdminReviewServiceImpl implements AdminReviewService {

    private final ReviewMapper reviewMapper;
    private final AiDraftProvider aiDraftProvider;

    @Override
    public PageResult<AdminReviewVO> page(Long shopId, AdminReviewQuery query) {
        query.normalize();
        Integer rating = query.getRating(); // 作用是筛选出评分等于 rating 的评论
        if(rating != null && (rating < 1 || rating > 5)) {
            throw new BizException(ErrorCode.PARAM_INVALID, "rating 只能是 1–5");
        }
        PageHelper.startPage(query.getPage(),query.getSize());
        List<AdminReviewVO> rows = reviewMapper.selectAdminPage(shopId, normalizeFilter(query.getFilter()),rating);
        return PageResult.of(query,new PageInfo<>(rows));
    }

    @Override
    public AiDraftVO aiDraft(Long shopId, Long reviewId) {
        Review review = requireReview(shopId, reviewId);
        return AiDraftVO.builder()
                .draft(aiDraftProvider.draft(review))
                .build();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void reply(Long shopId, Long reviewId, ReviewReplyRequest request) {
        requireReview(shopId,reviewId);
        int affected = reviewMapper.reply(reviewId,shopId,request.getContent().trim());
        if(affected == 0) {
            throw new BizException(ErrorCode.STATE_CONFLICT, "该评价已回复");
        }
    }

    private Review requireReview(Long shopId, Long reviewId) {
        Review review = reviewMapper.selectById(reviewId);
        if (review == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        if (!review.getShopId().equals(shopId)) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }
        return review;
    }

    /**
     * 归一化 filter 作用是 筛选出出包含 filter 的评论
     */
    private String normalizeFilter(String filter) {
        if(filter == null || filter.isBlank()) {
            return "ALL";
        }
        if(!Set.of("ALL","UNREPLIED","REPLIED").contains(filter)) {
            throw new BizException(ErrorCode.PARAM_INVALID, "filter 只能是 ALL、UNREPLIED、REPLIED");
        }
        return filter;
    }
}
