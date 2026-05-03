package com.example.sens.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.sens.entity.RoommateMatch;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RoommateMatchMapper extends BaseMapper<RoommateMatch> {

    /**
     * 根据用户ID查找收到的匹配请求
     */
    List<RoommateMatch> findByTargetUserId(@Param("targetUserId") Long targetUserId);

    /**
     * 根据用户ID查找发起的匹配请求
     */
    List<RoommateMatch> findByUserId(@Param("userId") Long userId);

    /**
     * 查找两个用户之间的匹配记录
     */
    RoommateMatch findByUserAndTarget(@Param("userId") Long userId, @Param("targetUserId") Long targetUserId);

}
