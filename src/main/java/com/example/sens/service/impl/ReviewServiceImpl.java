package com.example.sens.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.sens.entity.Review;
import com.example.sens.entity.User;
import com.example.sens.enums.OrderStatusEnum;
import com.example.sens.mapper.ReviewMapper;
import com.example.sens.service.ReviewService;
import com.example.sens.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewServiceImpl implements ReviewService {

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private UserService userService;

    @Override
    public BaseMapper<Review> getRepository() {
        return reviewMapper;
    }

    @Override
    public QueryWrapper<Review> getQueryWrapper(Review review) {
        QueryWrapper<Review> queryWrapper = new QueryWrapper<>();
        if (review != null) {
            if (review.getOrderId() != null) {
                queryWrapper.eq("order_id", review.getOrderId());
            }
            if (review.getPostId() != null) {
                queryWrapper.eq("post_id", review.getPostId());
            }
            if (review.getFromUserId() != null) {
                queryWrapper.eq("from_user_id", review.getFromUserId());
            }
            if (review.getToUserId() != null) {
                queryWrapper.eq("to_user_id", review.getToUserId());
            }
            if (review.getReviewType() != null) {
                queryWrapper.eq("review_type", review.getReviewType());
            }
        }
        return queryWrapper;
    }

    @Override
    public List<Review> findByPostId(Long postId) {
        return reviewMapper.findByPostId(postId);
    }

    @Override
    public List<Review> findByToUserId(Long toUserId) {
        return reviewMapper.findByToUserId(toUserId);
    }

    @Override
    public List<Review> findByOrderId(Long orderId) {
        return reviewMapper.findByOrderId(orderId);
    }

    @Override
    public Review findByOrderIdAndReviewType(Long orderId, Integer reviewType) {
        return reviewMapper.findByOrderIdAndReviewType(orderId, reviewType);
    }

    @Override
    public Page<Review> findByPostIdWithPage(Long postId, Page<Review> page) {
        return page.setRecords(reviewMapper.findByPostIdWithPage(postId, page));
    }

    @Override
    public Double getAverageScoreByToUserId(Long toUserId, Integer reviewType) {
        return reviewMapper.getAverageScoreByToUserId(toUserId, reviewType);
    }

    @Override
    public Integer countGoodReviewsByToUserId(Long toUserId) {
        return reviewMapper.countGoodReviewsByToUserId(toUserId);
    }

    @Override
    public Integer countCompletedOrdersByUserId(Long userId) {
        return reviewMapper.countCompletedOrdersByUserId(userId);
    }

    @Override
    public void updateUserReputationScore(Long userId) {
        User user = userService.get(userId);
        if (user == null) {
            return;
        }

        int completedOrders = countCompletedOrdersByUserId(userId);
        int goodReviews = countGoodReviewsByToUserId(userId);

        double baseScore = 5.0;
        double orderBonus = Math.min(completedOrders * 0.1, 2.0);
        double reviewBonus = Math.min(goodReviews * 0.2, 3.0);
        double reputationScore = Math.min(baseScore + orderBonus + reviewBonus, 10.0);

        user.setReputationScore(reputationScore);
        userService.update(user);
    }
}
