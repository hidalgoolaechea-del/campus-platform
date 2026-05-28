package com.campus.service;

import com.campus.utils.Result;

public interface InteractionService {
    Result<?> getSummary(Long userId);
    Result<?> getLikes(Long userId, Integer page, Integer pageSize);
    Result<?> getReplies(Long userId, Integer page, Integer pageSize);
    Result<?> getFollowers(Long userId, Integer page, Integer pageSize);
}
