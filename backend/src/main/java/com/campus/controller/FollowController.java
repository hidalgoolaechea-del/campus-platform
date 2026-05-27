package com.campus.controller;

import com.campus.service.FollowService;
import com.campus.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/follow")
public class FollowController {

    @Autowired
    private FollowService followService;

    @PostMapping("/{userId}")
    public Result<?> follow(@PathVariable Long userId, HttpServletRequest request) {
        Long myUserId = (Long) request.getAttribute("userId");
        return followService.follow(myUserId, userId);
    }

    @DeleteMapping("/{userId}")
    public Result<?> unfollow(@PathVariable Long userId, HttpServletRequest request) {
        Long myUserId = (Long) request.getAttribute("userId");
        if (myUserId == null) {
            return Result.error("请先登录");
        }
        return followService.unfollow(myUserId, userId);
    }

    @GetMapping("/following")
    public Result<?> getFollowing(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return followService.getFollowing(userId);
    }

    @GetMapping("/followers")
    public Result<?> getFollowers(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return followService.getFollowers(userId);
    }

    @GetMapping("/stats/{userId}")
    public Result<?> getFollowStats(@PathVariable Long userId) {
        return followService.getFollowStats(userId);
    }

    @GetMapping("/check/{userId}")
    public Result<?> isFollowing(@PathVariable Long userId, HttpServletRequest request) {
        Long myUserId = (Long) request.getAttribute("userId");
        return followService.isFollowing(myUserId, userId);
    }

    @GetMapping("/following/ids")
    public Result<?> getFollowingIds(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return followService.getFollowingIds(userId);
    }
}