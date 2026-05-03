package com.example.sens.controller.home;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.sens.controller.common.BaseController;
import com.example.sens.dto.JsonResult;
import com.example.sens.entity.RoommateMatch;
import com.example.sens.entity.User;
import com.example.sens.service.RoommateMatchService;
import com.example.sens.service.UserService;
import com.example.sens.util.PageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

/**
 * 室友匹配前端控制器
 */
@Controller
@RequestMapping("/roommate")
public class RoommateMatchController extends BaseController {

    @Autowired
    private RoommateMatchService roommateMatchService;

    @Autowired
    private UserService userService;

    /**
     * 个人主页 - 填写生活习惯
     */
    @GetMapping("/profile")
    public String profile(Model model) {
        User user = getLoginUser();
        if (user == null) {
            return "redirect:/login";
        }
        User currentUser = userService.get(user.getId());
        model.addAttribute("user", currentUser);
        return "home/roommate_profile";
    }

    /**
     * 保存个人生活习惯
     */
    @PostMapping("/profile/save")
    @ResponseBody
    @Transactional(rollbackFor = Exception.class)
    public JsonResult saveProfile(@ModelAttribute User user) {
        User loginUser = getLoginUser();
        if (loginUser == null) {
            return JsonResult.error("请先登录");
        }

        User saveUser = userService.get(loginUser.getId());
        saveUser.setGender(user.getGender());
        saveUser.setAge(user.getAge());
        saveUser.setOccupation(user.getOccupation());
        saveUser.setSleepSchedule(user.getSleepSchedule());
        saveUser.setPersonality(user.getPersonality());
        saveUser.setHygieneLevel(user.getHygieneLevel());
        saveUser.setHasPet(user.getHasPet());
        saveUser.setPetType(user.getPetType());
        saveUser.setSmoke(user.getSmoke());
        saveUser.setDrink(user.getDrink());
        saveUser.setCook(user.getCook());
        saveUser.setHobbies(user.getHobbies());
        saveUser.setProfileDesc(user.getProfileDesc());
        saveUser.setExpectGender(user.getExpectGender());
        saveUser.setExpectMinAge(user.getExpectMinAge());
        saveUser.setExpectMaxAge(user.getExpectMaxAge());
        saveUser.setAcceptPet(user.getAcceptPet());
        saveUser.setAcceptSmoke(user.getAcceptSmoke());
        saveUser.setAcceptDrink(user.getAcceptDrink());

        userService.insertOrUpdate(saveUser);
        return JsonResult.success("资料保存成功");
    }

    /**
     * 找室友 - 匹配列表
     */
    @GetMapping("/match")
    public String matchPage(
            @RequestParam(value = "page", defaultValue = "1") Integer pageNumber,
            @RequestParam(value = "size", defaultValue = "10") Integer pageSize,
            Model model) {
        User user = getLoginUser();
        if (user == null) {
            return "redirect:/login";
        }

        Page<User> page = PageUtil.initMpPage(pageNumber, pageSize, "matchScore", "desc");
        Page<User> matchPage = roommateMatchService.findMatchingRoommatesPage(user.getId(), page);

        model.addAttribute("page", matchPage);
        model.addAttribute("user", userService.get(user.getId()));
        return "home/roommate_match";
    }

    /**
     * 查看用户详情
     */
    @GetMapping("/user/{userId}")
    public String userDetail(@PathVariable("userId") Long userId, Model model) {
        User user = getLoginUser();
        if (user == null) {
            return "redirect:/login";
        }

        User targetUser = userService.get(userId);
        if (targetUser == null) {
            return renderNotFound();
        }

        if (!Objects.equals(user.getId(), userId)) {
            Double matchScore = roommateMatchService.calculateMatchScore(
                userService.get(user.getId()), 
                targetUser
            );
            model.addAttribute("matchScore", matchScore);
            model.addAttribute("matchTags", roommateMatchService.getMatchTags(
                userService.get(user.getId()), 
                targetUser
            ));
        }

        model.addAttribute("targetUser", targetUser);
        model.addAttribute("user", userService.get(user.getId()));
        return "home/roommate_user_detail";
    }

    /**
     * 发起匹配请求
     */
    @PostMapping("/send/{targetUserId}")
    @ResponseBody
    public JsonResult sendMatchRequest(@PathVariable("targetUserId") Long targetUserId) {
        User user = getLoginUser();
        if (user == null) {
            return JsonResult.error("请先登录");
        }

        try {
            RoommateMatch match = roommateMatchService.sendMatchRequest(user.getId(), targetUserId);
            return JsonResult.success("匹配请求已发送", match);
        } catch (IllegalArgumentException e) {
            return JsonResult.error(e.getMessage());
        }
    }

    /**
     * 收到的匹配请求
     */
    @GetMapping("/received")
    public String receivedMatches(Model model) {
        User user = getLoginUser();
        if (user == null) {
            return "redirect:/login";
        }

        List<RoommateMatch> matches = roommateMatchService.getReceivedMatches(user.getId());
        model.addAttribute("matches", matches);
        model.addAttribute("user", userService.get(user.getId()));
        return "home/roommate_received";
    }

    /**
     * 发出的匹配请求
     */
    @GetMapping("/sent")
    public String sentMatches(Model model) {
        User user = getLoginUser();
        if (user == null) {
            return "redirect:/login";
        }

        List<RoommateMatch> matches = roommateMatchService.getSentMatches(user.getId());
        model.addAttribute("matches", matches);
        model.addAttribute("user", userService.get(user.getId()));
        return "home/roommate_sent";
    }

    /**
     * 接受匹配请求
     */
    @PostMapping("/accept/{matchId}")
    @ResponseBody
    public JsonResult acceptMatch(@PathVariable("matchId") Long matchId) {
        User user = getLoginUser();
        if (user == null) {
            return JsonResult.error("请先登录");
        }

        try {
            RoommateMatch match = roommateMatchService.acceptMatch(matchId);
            return JsonResult.success("已接受匹配请求", match);
        } catch (IllegalArgumentException e) {
            return JsonResult.error(e.getMessage());
        }
    }

    /**
     * 拒绝匹配请求
     */
    @PostMapping("/reject/{matchId}")
    @ResponseBody
    public JsonResult rejectMatch(@PathVariable("matchId") Long matchId) {
        User user = getLoginUser();
        if (user == null) {
            return JsonResult.error("请先登录");
        }

        try {
            RoommateMatch match = roommateMatchService.rejectMatch(matchId);
            return JsonResult.success("已拒绝匹配请求", match);
        } catch (IllegalArgumentException e) {
            return JsonResult.error(e.getMessage());
        }
    }

}
