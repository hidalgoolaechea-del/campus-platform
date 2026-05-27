package com.campus.service.impl;

import com.campus.entity.Follow;
import com.campus.mapper.FollowMapper;
import com.campus.service.FollowService;
import com.campus.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FollowServiceImpl implements FollowService {

    @Autowired
    private FollowMapper followMapper;

    @Override
    @Transactional
    public Result<?> follow(Long userId, Long targetUserId) {
        if (userId.equals(targetUserId)) {
            return Result.error("不能关注自己");
        }
        Follow follow = new Follow();
        follow.setFollowerId(userId);
        follow.setFollowingId(targetUserId);
        followMapper.insert(follow);
        return Result.success("关注成功");
    }

    @Override
    @Transactional
    public Result<?> unfollow(Long userId, Long targetUserId) {
        if (userId == null || targetUserId == null) {
            return Result.error("请先登录或指定用户");
        }
        int n = followMapper.delete(userId, targetUserId);
        if (n == 0) {
            return Result.error("未找到关注关系，可能已取消");
        }
        return Result.success("取消关注成功");
    }

    @Override
    public Result<?> getFollowing(Long userId) {
        List<Follow> following = followMapper.findFollowingByUserId(userId);
        return Result.success(following);
    }

    @Override
    public Result<?> getFollowers(Long userId) {
        List<Follow> followers = followMapper.findFollowersByUserId(userId);
        return Result.success(followers);
    }

    @Override
    public Result<?> getFollowStats(Long userId) {
        int followingCount = followMapper.countFollowing(userId);
        int followersCount = followMapper.countFollowers(userId);
        Map<String, Object> stats = new HashMap<>();
        stats.put("followingCount", followingCount);
        stats.put("followersCount", followersCount);
        return Result.success(stats);
    }

    @Override
    public Result<?> isFollowing(Long userId, Long targetUserId) {
        Follow follow = followMapper.findByFollowerAndFollowing(userId, targetUserId);
        return Result.success(follow != null);
    }

    @Override
    public Result<?> getFollowingIds(Long userId) {
        List<Long> followingIds = followMapper.findFollowingIds(userId);
        return Result.success(followingIds);
    }
}
