package com.baixiagu.takeout.review.mapper;

import com.baixiagu.takeout.merchant.vo.AdminReviewVO;
import com.baixiagu.takeout.review.entity.Review;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * review 表
 */
@Mapper
public interface ReviewMapper {

    List<AdminReviewVO> selectAdminPage(@Param("shopId") Long shopId,
                                        @Param("filter") String filter,
                                        @Param("rating") Integer rating);

    Review selectById(@Param("reviewId") Long reviewId);

    int reply(@Param("reviewId") Long reviewId,
              @Param("shopId") Long shopId,
              @Param("content") String content);

    int countByOrderId(@Param("orderId") Long orderId);
}
