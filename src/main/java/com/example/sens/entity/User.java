package com.example.sens.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.sens.common.base.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.util.Date;

/**
 * 用户信息
 */
@Data
@TableName("user")
public class User extends BaseEntity {

    /**
     * 账号
     */
    private String userName;

    /**
     * 姓名称
     */
    private String userDisplayName;

    /**
     * 密码
     */
    @JsonIgnore
    private String userPass;

    /**
     * 身份证号码
     */
    private String idCard;

    /**
     * 头像
     */
    private String userAvatar;

    /**
     * 说明
     */
    private String userDesc;

    /**
     * 0 正常
     * 1 禁用
     * 2 已删除
     */
    private Integer status = 0;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 电子邮箱
     */
    private String email;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 余额
     */
    private Long money;

    /**
     * 角色名称
     */
    @TableField(exist = false)
    private Role role;

    // ========================== 合租匹配相关字段 ==========================

    /**
     * 性别：0男，1女，2不限
     */
    private Integer gender;

    /**
     * 年龄
     */
    private Integer age;

    /**
     * 职业
     */
    private String occupation;

    /**
     * 作息习惯：0早睡早起，1晚睡晚起，2规律作息，3不规律
     */
    private Integer sleepSchedule;

    /**
     * 性格：0内向，1外向，2开朗，3稳重，4活泼
     */
    private Integer personality;

    /**
     * 是否讲卫生：0一般，1爱干净，2非常爱干净
     */
    private Integer hygieneLevel;

    /**
     * 是否养宠物：0不养，1养宠物
     */
    private Integer hasPet;

    /**
     * 宠物类型：0狗，1猫，2其他
     */
    private Integer petType;

    /**
     * 是否吸烟：0不吸烟，1吸烟
     */
    private Integer smoke;

    /**
     * 是否喝酒：0不喝酒，1喝酒
     */
    private Integer drink;

    /**
     * 是否做饭：0不做，1偶尔做，2经常做
     */
    private Integer cook;

    /**
     * 兴趣爱好（多个用逗号分隔）：音乐,电影,阅读,运动,旅行,游戏,美食等
     */
    private String hobbies;

    /**
     * 个人简介（用于合租匹配展示）
     */
    private String profileDesc;

    /**
     * 期望室友性别：0男，1女，2不限
     */
    private Integer expectGender;

    /**
     * 期望室友年龄范围最小值
     */
    private Integer expectMinAge;

    /**
     * 期望室友年龄范围最大值
     */
    private Integer expectMaxAge;

    /**
     * 是否接受室友养宠物：0不接受，1接受
     */
    private Integer acceptPet;

    /**
     * 是否接受室友吸烟：0不接受，1接受
     */
    private Integer acceptSmoke;

    /**
     * 是否接受室友喝酒：0不接受，1接受
     */
    private Integer acceptDrink;

    /**
     * 匹配分数（用于匹配结果展示）
     */
    @TableField(exist = false)
    private Double matchScore;

    /**
     * 匹配标签（用于匹配结果展示）
     */
    @TableField(exist = false)
    private String matchTags;

}
