package com.baixiagu.takeout.merchant.service.impl;

import com.baixiagu.takeout.merchant.entity.AiDraftProvider;
import com.baixiagu.takeout.merchant.service.AdminReviewService;
import com.baixiagu.takeout.review.mapper.ReviewMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class AdminReviewServiceImpl implements AdminReviewService {

    private final ReviewMapper reviewMapper;
    private final AiDraftProvider aiDraftProvider;
}
