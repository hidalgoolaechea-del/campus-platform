package com.campus.service;

import com.campus.utils.Result;

public interface FollowService {
    Result<?> follow(Long userId, Long targetUserId);
    Result<?> unfollow(Long userId, Long targetUserId);
    Result<?> getFollowing(Long userId);
    Result<?> getFollowers(Long userId);
    Result<?> getFollowStats(Long userId);
    Result<?> isFollowing(Long userId, Long targetUserId);
    Result<?> getFollowingIds(Long userId);
}
