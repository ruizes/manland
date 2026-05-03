package com.example.sens.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.sens.common.base.BaseEntity;
import lombok.Data;

import java.util.Date;

/**
 * 室友匹配记录
 */
@Data
@TableName("roommate_match")
public class RoommateMatch extends BaseEntity {

    /**
     * 发起匹配的用户ID
     */
    private Long userId;

    /**
     * 被匹配的用户ID
     */
    private Long targetUserId;

    /**
     * 匹配分数
     */
    private Double matchScore;

    /**
     * 匹配标签（多个用逗号分隔）
     */
    private String matchTags;

    /**
     * 匹配状态：0待处理，1已接受，2已拒绝
     */
    private Integer status;

    /**
     * 匹配时间
     */
    private Date matchTime;

    /**
     * 发起用户信息
     */
    @TableField(exist = false)
    private User user;

    /**
     * 目标用户信息
     */
    @TableField(exist = false)
    private User targetUser;

}
