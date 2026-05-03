package com.example.sens.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.sens.common.base.BaseService;
import com.example.sens.entity.RoommateMatch;
import com.example.sens.entity.User;

import java.util.List;

/**
 * 室友匹配服务接口
 */
public interface RoommateMatchService extends BaseService<RoommateMatch, Long> {

    /**
     * 计算两个用户之间的匹配分数
     */
    Double calculateMatchScore(User user1, User user2);

    /**
     * 为用户推荐匹配的室友
     */
    List<User> findMatchingRoommates(Long userId, Integer limit);

    /**
     * 分页查找匹配的室友
     */
    Page<User> findMatchingRoommatesPage(Long userId, Page<User> page);

    /**
     * 发起室友匹配请求
     */
    RoommateMatch sendMatchRequest(Long userId, Long targetUserId);

    /**
     * 接受匹配请求
     */
    RoommateMatch acceptMatch(Long matchId);

    /**
     * 拒绝匹配请求
     */
    RoommateMatch rejectMatch(Long matchId);

    /**
     * 获取收到的匹配请求
     */
    List<RoommateMatch> getReceivedMatches(Long targetUserId);

    /**
     * 获取发起的匹配请求
     */
    List<RoommateMatch> getSentMatches(Long userId);

    /**
     * 获取匹配标签
     */
    String getMatchTags(User user1, User user2);

}
