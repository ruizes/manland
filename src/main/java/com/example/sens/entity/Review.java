package com.example.sens.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.sens.common.base.BaseEntity;
import lombok.Data;

@Data
@TableName("t_review")
public class Review extends BaseEntity {

    private Long orderId;

    private Long postId;

    private Long fromUserId;

    private Long toUserId;

    private Integer reviewType;

    private Integer houseQualityScore;

    private Integer serviceAttitudeScore;

    private Integer hygieneScore;

    private Integer complianceScore;

    private String content;

    private Integer isAnonymous;

    @TableField(exist = false)
    private Order order;

    @TableField(exist = false)
    private Post post;

    @TableField(exist = false)
    private User fromUser;

    @TableField(exist = false)
    private User toUser;

    public Double getAverageScore() {
        int count = 0;
        int total = 0;
        if (houseQualityScore != null && houseQualityScore > 0) {
            total += houseQualityScore;
            count++;
        }
        if (serviceAttitudeScore != null && serviceAttitudeScore > 0) {
            total += serviceAttitudeScore;
            count++;
        }
        if (hygieneScore != null && hygieneScore > 0) {
            total += hygieneScore;
            count++;
        }
        if (complianceScore != null && complianceScore > 0) {
            total += complianceScore;
            count++;
        }
        return count > 0 ? (double) total / count : 0.0;
    }
}
