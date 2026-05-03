package com.example.sens.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.sens.common.base.BaseService;
import com.example.sens.entity.Review;

import java.util.List;

public interface ReviewService extends BaseService<Review, Long> {

    List<Review> findByPostId(Long postId);

    List<Review> findByToUserId(Long toUserId);

    List<Review> findByOrderId(Long orderId);

    Review findByOrderIdAndReviewType(Long orderId, Integer reviewType);

    Page<Review> findByPostIdWithPage(Long postId, Page<Review> page);

    Double getAverageScoreByToUserId(Long toUserId, Integer reviewType);

    Integer countGoodReviewsByToUserId(Long toUserId);

    Integer countCompletedOrdersByUserId(Long userId);

    void updateUserReputationScore(Long userId);
}
