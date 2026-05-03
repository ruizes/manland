package com.example.sens.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.sens.entity.RoommateMatch;
import com.example.sens.entity.User;
import com.example.sens.enums.RoleEnum;
import com.example.sens.mapper.RoommateMatchMapper;
import com.example.sens.mapper.UserMapper;
import com.example.sens.service.RoleService;
import com.example.sens.service.RoommateMatchService;
import com.example.sens.service.UserService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 室友匹配服务实现类
 */
@Service
public class RoommateMatchServiceImpl implements RoommateMatchService {

    @Autowired
    private UserService userService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RoommateMatchMapper roommateMatchMapper;

    @Autowired
    private RoleService roleService;

    private static final double WEIGHT_SLEEP_SCHEDULE = 0.15;
    private static final double WEIGHT_PERSONALITY = 0.10;
    private static final double WEIGHT_HYGIENE = 0.12;
    private static final double WEIGHT_PET = 0.10;
    private static final double WEIGHT_SMOKE = 0.08;
    private static final double WEIGHT_DRINK = 0.08;
    private static final double WEIGHT_COOK = 0.07;
    private static final double WEIGHT_HOBBIES = 0.15;
    private static final double WEIGHT_GENDER = 0.05;
    private static final double WEIGHT_AGE = 0.10;

    private static final Map<Integer, String> SLEEP_SCHEDULE_MAP = new HashMap<>();
    private static final Map<Integer, String> PERSONALITY_MAP = new HashMap<>();
    private static final Map<Integer, String> HYGIENE_MAP = new HashMap<>();
    private static final Map<Integer, String> GENDER_MAP = new HashMap<>();

    static {
        SLEEP_SCHEDULE_MAP.put(0, "早睡早起");
        SLEEP_SCHEDULE_MAP.put(1, "晚睡晚起");
        SLEEP_SCHEDULE_MAP.put(2, "规律作息");
        SLEEP_SCHEDULE_MAP.put(3, "不规律");

        PERSONALITY_MAP.put(0, "内向");
        PERSONALITY_MAP.put(1, "外向");
        PERSONALITY_MAP.put(2, "开朗");
        PERSONALITY_MAP.put(3, "稳重");
        PERSONALITY_MAP.put(4, "活泼");

        HYGIENE_MAP.put(0, "一般");
        HYGIENE_MAP.put(1, "爱干净");
        HYGIENE_MAP.put(2, "非常爱干净");

        GENDER_MAP.put(0, "男");
        GENDER_MAP.put(1, "女");
        GENDER_MAP.put(2, "不限");
    }

    @Override
    public BaseMapper<RoommateMatch> getRepository() {
        return roommateMatchMapper;
    }

    @Override
    public QueryWrapper<RoommateMatch> getQueryWrapper(RoommateMatch roommateMatch) {
        QueryWrapper<RoommateMatch> queryWrapper = new QueryWrapper<>();
        if (roommateMatch != null) {
            if (roommateMatch.getUserId() != null) {
                queryWrapper.eq("user_id", roommateMatch.getUserId());
            }
            if (roommateMatch.getTargetUserId() != null) {
                queryWrapper.eq("target_user_id", roommateMatch.getTargetUserId());
            }
            if (roommateMatch.getStatus() != null) {
                queryWrapper.eq("status", roommateMatch.getStatus());
            }
        }
        return queryWrapper;
    }

    @Override
    public Double calculateMatchScore(User user1, User user2) {
        if (user1 == null || user2 == null) {
            return 0.0;
        }

        double totalScore = 0.0;
        double totalWeight = 0.0;

        if (user1.getSleepSchedule() != null && user2.getSleepSchedule() != null) {
            double score = calculateCategoricalSimilarity(
                user1.getSleepSchedule(), 
                user2.getSleepSchedule(),
                4
            );
            totalScore += score * WEIGHT_SLEEP_SCHEDULE;
            totalWeight += WEIGHT_SLEEP_SCHEDULE;
        }

        if (user1.getPersonality() != null && user2.getPersonality() != null) {
            double score = calculatePersonalitySimilarity(
                user1.getPersonality(), 
                user2.getPersonality()
            );
            totalScore += score * WEIGHT_PERSONALITY;
            totalWeight += WEIGHT_PERSONALITY;
        }

        if (user1.getHygieneLevel() != null && user2.getHygieneLevel() != null) {
            double score = calculateCategoricalSimilarity(
                user1.getHygieneLevel(), 
                user2.getHygieneLevel(),
                3
            );
            totalScore += score * WEIGHT_HYGIENE;
            totalWeight += WEIGHT_HYGIENE;
        }

        if (user1.getHasPet() != null && user2.getAcceptPet() != null &&
            user2.getHasPet() != null && user1.getAcceptPet() != null) {
            double score = calculatePetSimilarity(user1, user2);
            totalScore += score * WEIGHT_PET;
            totalWeight += WEIGHT_PET;
        }

        if (user1.getSmoke() != null && user2.getAcceptSmoke() != null &&
            user2.getSmoke() != null && user1.getAcceptSmoke() != null) {
            double score = calculateHabitSimilarity(
                user1.getSmoke(), user2.getAcceptSmoke(),
                user2.getSmoke(), user1.getAcceptSmoke()
            );
            totalScore += score * WEIGHT_SMOKE;
            totalWeight += WEIGHT_SMOKE;
        }

        if (user1.getDrink() != null && user2.getAcceptDrink() != null &&
            user2.getDrink() != null && user1.getAcceptDrink() != null) {
            double score = calculateHabitSimilarity(
                user1.getDrink(), user2.getAcceptDrink(),
                user2.getDrink(), user1.getAcceptDrink()
            );
            totalScore += score * WEIGHT_DRINK;
            totalWeight += WEIGHT_DRINK;
        }

        if (user1.getCook() != null && user2.getCook() != null) {
            double score = calculateCategoricalSimilarity(
                user1.getCook(), 
                user2.getCook(),
                3
            );
            totalScore += score * WEIGHT_COOK;
            totalWeight += WEIGHT_COOK;
        }

        if (StringUtils.isNotEmpty(user1.getHobbies()) && StringUtils.isNotEmpty(user2.getHobbies())) {
            double score = calculateHobbySimilarity(user1.getHobbies(), user2.getHobbies());
            totalScore += score * WEIGHT_HOBBIES;
            totalWeight += WEIGHT_HOBBIES;
        }

        if (user1.getExpectGender() != null && user2.getGender() != null &&
            user2.getExpectGender() != null && user1.getGender() != null) {
            double score = calculateGenderSimilarity(user1, user2);
            totalScore += score * WEIGHT_GENDER;
            totalWeight += WEIGHT_GENDER;
        }

        if (user1.getAge() != null && user2.getAge() != null) {
            double score = calculateAgeSimilarity(user1.getAge(), user2.getAge());
            totalScore += score * WEIGHT_AGE;
            totalWeight += WEIGHT_AGE;
        }

        if (totalWeight == 0) {
            return 0.0;
        }

        return Math.round((totalScore / totalWeight) * 100.0) / 100.0;
    }

    private double calculateCategoricalSimilarity(Integer val1, Integer val2, int totalCategories) {
        if (val1.equals(val2)) {
            return 1.0;
        }
        int diff = Math.abs(val1 - val2);
        return 1.0 - (double) diff / (totalCategories - 1);
    }

    private double calculatePersonalitySimilarity(Integer p1, Integer p2) {
        int[][] similarityMatrix = {
            {100, 50, 60, 80, 50},
            {50, 100, 90, 60, 85},
            {60, 90, 100, 70, 95},
            {80, 60, 70, 100, 65},
            {50, 85, 95, 65, 100}
        };
        if (p1 >= 0 && p1 < 5 && p2 >= 0 && p2 < 5) {
            return similarityMatrix[p1][p2] / 100.0;
        }
        return 0.5;
    }

    private double calculatePetSimilarity(User user1, User user2) {
        boolean user1AcceptsUser2 = user1.getHasPet() == 0 || user2.getAcceptPet() == 1;
        boolean user2AcceptsUser1 = user2.getHasPet() == 0 || user1.getAcceptPet() == 1;
        
        if (user1AcceptsUser2 && user2AcceptsUser1) {
            if (user1.getHasPet() == 1 && user2.getHasPet() == 1) {
                if (Objects.equals(user1.getPetType(), user2.getPetType())) {
                    return 1.0;
                }
                return 0.8;
            }
            return 0.9;
        }
        if (user1AcceptsUser2 || user2AcceptsUser1) {
            return 0.4;
        }
        return 0.1;
    }

    private double calculateHabitSimilarity(
        Integer habit1, Integer accept1,
        Integer habit2, Integer accept2
    ) {
        boolean acceptHabit1 = habit1 == 0 || accept1 == 1;
        boolean acceptHabit2 = habit2 == 0 || accept2 == 1;
        
        if (acceptHabit1 && acceptHabit2) {
            if (Objects.equals(habit1, habit2)) {
                return 1.0;
            }
            return 0.8;
        }
        if (acceptHabit1 || acceptHabit2) {
            return 0.4;
        }
        return 0.2;
    }

    private double calculateHobbySimilarity(String hobbies1, String hobbies2) {
        Set<String> set1 = new HashSet<>(Arrays.asList(hobbies1.split(",")));
        Set<String> set2 = new HashSet<>(Arrays.asList(hobbies2.split(",")));
        
        if (set1.isEmpty() || set2.isEmpty()) {
            return 0.5;
        }
        
        Set<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);
        
        Set<String> union = new HashSet<>(set1);
        union.addAll(set2);
        
        return (double) intersection.size() / union.size();
    }

    private double calculateGenderSimilarity(User user1, User user2) {
        boolean user1AcceptsUser2 = user1.getExpectGender() == 2 || 
            Objects.equals(user1.getExpectGender(), user2.getGender());
        boolean user2AcceptsUser1 = user2.getExpectGender() == 2 ||
            Objects.equals(user2.getExpectGender(), user1.getGender());
        
        if (user1AcceptsUser2 && user2AcceptsUser1) {
            return 1.0;
        }
        if (user1AcceptsUser2 || user2AcceptsUser1) {
            return 0.5;
        }
        return 0.1;
    }

    private double calculateAgeSimilarity(Integer age1, Integer age2) {
        int diff = Math.abs(age1 - age2);
        if (diff <= 2) {
            return 1.0;
        } else if (diff <= 5) {
            return 0.8;
        } else if (diff <= 10) {
            return 0.5;
        } else {
            return 0.3;
        }
    }

    @Override
    public String getMatchTags(User user1, User user2) {
        List<String> tags = new ArrayList<>();

        if (user1.getSleepSchedule() != null && user2.getSleepSchedule() != null &&
            Objects.equals(user1.getSleepSchedule(), user2.getSleepSchedule())) {
            tags.add(SLEEP_SCHEDULE_MAP.getOrDefault(user1.getSleepSchedule(), "作息相同"));
        }

        if (user1.getPersonality() != null && user2.getPersonality() != null &&
            Objects.equals(user1.getPersonality(), user2.getPersonality())) {
            tags.add(PERSONALITY_MAP.getOrDefault(user1.getPersonality(), "性格相似"));
        }

        if (user1.getHygieneLevel() != null && user2.getHygieneLevel() != null &&
            Objects.equals(user1.getHygieneLevel(), user2.getHygieneLevel())) {
            tags.add(HYGIENE_MAP.getOrDefault(user1.getHygieneLevel(), "卫生习惯相同"));
        }

        if (StringUtils.isNotEmpty(user1.getHobbies()) && StringUtils.isNotEmpty(user2.getHobbies())) {
            Set<String> set1 = new HashSet<>(Arrays.asList(user1.getHobbies().split(",")));
            Set<String> set2 = new HashSet<>(Arrays.asList(user2.getHobbies().split(",")));
            set1.retainAll(set2);
            if (!set1.isEmpty()) {
                tags.add("有共同爱好");
            }
        }

        if (user1.getAge() != null && user2.getAge() != null) {
            int diff = Math.abs(user1.getAge() - user2.getAge());
            if (diff <= 5) {
                tags.add("年龄相近");
            }
        }

        return String.join(",", tags);
    }

    @Override
    public List<User> findMatchingRoommates(Long userId, Integer limit) {
        User currentUser = userService.get(userId);
        if (currentUser == null) {
            return new ArrayList<>();
        }

        Long tenantRoleId = roleService.findByRoleName(RoleEnum.USER.getValue()).getId();
        
        List<User> allTenants = userMapper.findByRoleId(tenantRoleId, null);
        
        List<User> candidates = allTenants.stream()
            .filter(u -> !u.getId().equals(userId))
            .filter(u -> u.getStatus() != null && u.getStatus() == 0)
            .collect(Collectors.toList());

        List<User> result = new ArrayList<>();
        for (User candidate : candidates) {
            double score = calculateMatchScore(currentUser, candidate);
            if (score >= 0.3) {
                candidate.setMatchScore(score);
                candidate.setMatchTags(getMatchTags(currentUser, candidate));
                result.add(candidate);
            }
        }

        result.sort((u1, u2) -> Double.compare(u2.getMatchScore(), u1.getMatchScore()));

        if (limit != null && limit > 0 && result.size() > limit) {
            return result.subList(0, limit);
        }

        return result;
    }

    @Override
    public Page<User> findMatchingRoommatesPage(Long userId, Page<User> page) {
        List<User> allMatches = findMatchingRoommates(userId, null);
        
        int start = (int) ((page.getCurrent() - 1) * page.getSize());
        int end = Math.min(start + (int) page.getSize(), allMatches.size());
        
        List<User> pageList = start >= allMatches.size() 
            ? new ArrayList<>() 
            : allMatches.subList(start, end);
        
        page.setRecords(pageList);
        page.setTotal(allMatches.size());
        
        return page;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RoommateMatch sendMatchRequest(Long userId, Long targetUserId) {
        if (userId.equals(targetUserId)) {
            throw new IllegalArgumentException("不能向自己发起匹配请求");
        }

        RoommateMatch existing = roommateMatchMapper.findByUserAndTarget(userId, targetUserId);
        if (existing != null && existing.getStatus() == 0) {
            throw new IllegalArgumentException("已存在待处理的匹配请求");
        }

        User user1 = userService.get(userId);
        User user2 = userService.get(targetUserId);

        RoommateMatch match = new RoommateMatch();
        match.setUserId(userId);
        match.setTargetUserId(targetUserId);
        match.setMatchScore(calculateMatchScore(user1, user2));
        match.setMatchTags(getMatchTags(user1, user2));
        match.setStatus(0);
        match.setMatchTime(new Date());
        match.setCreateTime(new Date());
        match.setUpdateTime(new Date());

        roommateMatchMapper.insert(match);
        return match;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RoommateMatch acceptMatch(Long matchId) {
        RoommateMatch match = roommateMatchMapper.selectById(matchId);
        if (match == null) {
            throw new IllegalArgumentException("匹配记录不存在");
        }
        match.setStatus(1);
        match.setUpdateTime(new Date());
        roommateMatchMapper.updateById(match);
        return match;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RoommateMatch rejectMatch(Long matchId) {
        RoommateMatch match = roommateMatchMapper.selectById(matchId);
        if (match == null) {
            throw new IllegalArgumentException("匹配记录不存在");
        }
        match.setStatus(2);
        match.setUpdateTime(new Date());
        roommateMatchMapper.updateById(match);
        return match;
    }

    @Override
    public List<RoommateMatch> getReceivedMatches(Long targetUserId) {
        List<RoommateMatch> matches = roommateMatchMapper.findByTargetUserId(targetUserId);
        for (RoommateMatch match : matches) {
            match.setUser(userService.get(match.getUserId()));
            match.setTargetUser(userService.get(match.getTargetUserId()));
        }
        return matches;
    }

    @Override
    public List<RoommateMatch> getSentMatches(Long userId) {
        List<RoommateMatch> matches = roommateMatchMapper.findByUserId(userId);
        for (RoommateMatch match : matches) {
            match.setUser(userService.get(match.getUserId()));
            match.setTargetUser(userService.get(match.getTargetUserId()));
        }
        return matches;
    }
}
