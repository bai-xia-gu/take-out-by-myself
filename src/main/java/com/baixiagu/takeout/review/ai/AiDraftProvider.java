package com.baixiagu.takeout.review.ai;


import com.baixiagu.takeout.review.entity.Review;

/**
 * 回复草稿生成器。接真实模型时新增一个实现即可，Service 不用改。
 */
public interface AiDraftProvider {

    String draft(Review review);
}
