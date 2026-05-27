package com.campus.service;

import com.campus.utils.Result;

public interface MessageService {
    Result<?> sendMessage(Long fromUserId, Long toUserId, String content);
    Result<?> getConversations(Long userId);
    Result<?> getChatHistory(Long userId1, Long userId2);
    Result<?> markAsRead(Long userId, Long fromUserId);
    Result<?> getUnreadCount(Long userId);
    Result<?> deleteConversation(Long userId, Long peerId);
    Result<?> clearAll(Long userId);
    Result<?> deleteMessage(Long userId, Long messageId);
}
