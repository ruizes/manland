package com.example.sens.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.sens.entity.Review;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ReviewMapper extends BaseMapper<Review> {

    List<Review> findByPostId(@Param("postId") Long postId);

    List<Review> findByToUserId(@Param("toUserId") Long toUserId);

    List<Review> findByOrderId(@Param("orderId") Long orderId);

    Review findByOrderIdAndReviewType(@Param("orderId") Long orderId, @Param("reviewType") Integer reviewType);

    List<Review> findByPostIdWithPage(@Param("postId") Long postId, Page page);

    Double getAverageScoreByToUserId(@Param("toUserId") Long toUserId, @Param("reviewType") Integer reviewType);

    Integer countGoodReviewsByToUserId(@Param("toUserId") Long toUserId);

    Integer countCompletedOrdersByUserId(@Param("userId") Long userId);
}
