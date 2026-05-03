package com.example.sens.controller.home;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.sens.controller.common.BaseController;
import com.example.sens.dto.JsonResult;
import com.example.sens.entity.Order;
import com.example.sens.entity.Post;
import com.example.sens.entity.Review;
import com.example.sens.entity.User;
import com.example.sens.enums.OrderStatusEnum;
import com.example.sens.enums.ReviewTypeEnum;
import com.example.sens.service.OrderService;
import com.example.sens.service.PostService;
import com.example.sens.service.ReviewService;
import com.example.sens.service.UserService;
import com.example.sens.util.PageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Objects;

@Controller
@RequestMapping("/review")
public class ReviewController extends BaseController {

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private PostService postService;

    @Autowired
    private UserService userService;

    @GetMapping("/tenant/{orderId}")
    public String tenantReviewPage(@PathVariable("orderId") Long orderId, Model model) {
        User loginUser = getLoginUser();
        if (loginUser == null) {
            return "redirect:/login";
        }

        Order order = orderService.get(orderId);
        if (order == null) {
            return renderNotFound();
        }

        if (!Objects.equals(order.getUserId(), loginUser.getId())) {
            return renderNotAllowAccess();
        }

        if (!OrderStatusEnum.FINISHED.getCode().equals(order.getStatus())) {
            return renderNotAllowAccess();
        }

        Review existingReview = reviewService.findByOrderIdAndReviewType(orderId, ReviewTypeEnum.TENANT_TO_OWNER.getCode());
        if (existingReview != null) {
            model.addAttribute("review", existingReview);
            model.addAttribute("alreadyReviewed", true);
        }

        Post post = postService.get(order.getPostId());
        User ownerUser = userService.get(order.getOwnerUserId());

        model.addAttribute("order", order);
        model.addAttribute("post", post);
        model.addAttribute("ownerUser", ownerUser);
        model.addAttribute("reviewType", ReviewTypeEnum.TENANT_TO_OWNER.getCode());

        return "home/review_tenant";
    }

    @GetMapping("/owner/{orderId}")
    public String ownerReviewPage(@PathVariable("orderId") Long orderId, Model model) {
        User loginUser = getLoginUser();
        if (loginUser == null) {
            return "redirect:/login";
        }

        Order order = orderService.get(orderId);
        if (order == null) {
            return renderNotFound();
        }

        if (!Objects.equals(order.getOwnerUserId(), loginUser.getId())) {
            return renderNotAllowAccess();
        }

        if (!OrderStatusEnum.FINISHED.getCode().equals(order.getStatus())) {
            return renderNotAllowAccess();
        }

        Review existingReview = reviewService.findByOrderIdAndReviewType(orderId, ReviewTypeEnum.OWNER_TO_TENANT.getCode());
        if (existingReview != null) {
            model.addAttribute("review", existingReview);
            model.addAttribute("alreadyReviewed", true);
        }

        Post post = postService.get(order.getPostId());
        User tenantUser = userService.get(order.getUserId());

        model.addAttribute("order", order);
        model.addAttribute("post", post);
        model.addAttribute("tenantUser", tenantUser);
        model.addAttribute("reviewType", ReviewTypeEnum.OWNER_TO_TENANT.getCode());

        return "home/review_owner";
    }

    @PostMapping("/submit")
    @Transactional
    @ResponseBody
    public JsonResult submitReview(
            @RequestParam("orderId") Long orderId,
            @RequestParam("reviewType") Integer reviewType,
            @RequestParam(value = "houseQualityScore", required = false) Integer houseQualityScore,
            @RequestParam(value = "serviceAttitudeScore", required = false) Integer serviceAttitudeScore,
            @RequestParam(value = "hygieneScore", required = false) Integer hygieneScore,
            @RequestParam(value = "complianceScore", required = false) Integer complianceScore,
            @RequestParam(value = "content", required = false) String content,
            @RequestParam(value = "isAnonymous", required = false, defaultValue = "0") Integer isAnonymous) {

        User loginUser = getLoginUser();
        if (loginUser == null) {
            return JsonResult.error("请先登录");
        }

        Order order = orderService.get(orderId);
        if (order == null) {
            return JsonResult.error("订单不存在");
        }

        if (!OrderStatusEnum.FINISHED.getCode().equals(order.getStatus())) {
            return JsonResult.error("订单未完结，无法评价");
        }

        Review existingReview = reviewService.findByOrderIdAndReviewType(orderId, reviewType);
        if (existingReview != null) {
            return JsonResult.error("您已评价过该订单");
        }

        Review review = new Review();
        review.setOrderId(orderId);
        review.setPostId(order.getPostId());
        review.setReviewType(reviewType);
        review.setContent(content);
        review.setCreateTime(new Date());
        review.setUpdateTime(new Date());

        if (ReviewTypeEnum.TENANT_TO_OWNER.getCode().equals(reviewType)) {
            if (!Objects.equals(order.getUserId(), loginUser.getId())) {
                return JsonResult.error("没有权限评价此订单");
            }
            review.setFromUserId(loginUser.getId());
            review.setToUserId(order.getOwnerUserId());
            review.setHouseQualityScore(houseQualityScore);
            review.setServiceAttitudeScore(serviceAttitudeScore);
            review.setIsAnonymous(isAnonymous);
        } else if (ReviewTypeEnum.OWNER_TO_TENANT.getCode().equals(reviewType)) {
            if (!Objects.equals(order.getOwnerUserId(), loginUser.getId())) {
                return JsonResult.error("没有权限评价此订单");
            }
            review.setFromUserId(loginUser.getId());
            review.setToUserId(order.getUserId());
            review.setHygieneScore(hygieneScore);
            review.setComplianceScore(complianceScore);
            review.setIsAnonymous(0);
        } else {
            return JsonResult.error("无效的评价类型");
        }

        reviewService.insert(review);
        reviewService.updateUserReputationScore(review.getToUserId());

        return JsonResult.success("评价成功", review.getId());
    }

    @GetMapping("/post/{postId}")
    public String postReviews(@PathVariable("postId") Long postId,
                              @RequestParam(value = "page", defaultValue = "0") Integer pageNumber,
                              @RequestParam(value = "size", defaultValue = "10") Integer pageSize,
                              Model model) {
        Page page = PageUtil.initMpPage(pageNumber, pageSize, "createTime", "desc");
        Page<Review> reviewPage = reviewService.findByPostIdWithPage(postId, page);

        for (Review review : reviewPage.getRecords()) {
            if (review.getFromUserId() != null) {
                User fromUser = userService.get(review.getFromUserId());
                review.setFromUser(fromUser);
            }
            if (review.getToUserId() != null) {
                User toUser = userService.get(review.getToUserId());
                review.setToUser(toUser);
            }
        }

        Post post = postService.get(postId);
        model.addAttribute("post", post);
        model.addAttribute("reviews", reviewPage.getRecords());
        model.addAttribute("pageInfo", PageUtil.convertPageVo(page));

        return "home/review_list";
    }

    @GetMapping("/user/{userId}")
    public String userReviews(@PathVariable("userId") Long userId,
                              @RequestParam(value = "page", defaultValue = "0") Integer pageNumber,
                              @RequestParam(value = "size", defaultValue = "10") Integer pageSize,
                              Model model) {
        User user = userService.get(userId);
        if (user == null) {
            return renderNotFound();
        }

        List<Review> reviews = reviewService.findByToUserId(userId);
        for (Review review : reviews) {
            if (review.getFromUserId() != null) {
                User fromUser = userService.get(review.getFromUserId());
                review.setFromUser(fromUser);
            }
        }

        Integer completedOrders = reviewService.countCompletedOrdersByUserId(userId);
        Integer goodReviews = reviewService.countGoodReviewsByToUserId(userId);

        user.setCompletedOrderCount(completedOrders);
        user.setGoodReviewCount(goodReviews);

        model.addAttribute("user", user);
        model.addAttribute("reviews", reviews);
        model.addAttribute("completedOrders", completedOrders);
        model.addAttribute("goodReviews", goodReviews);

        return "home/user_reviews";
    }
}
