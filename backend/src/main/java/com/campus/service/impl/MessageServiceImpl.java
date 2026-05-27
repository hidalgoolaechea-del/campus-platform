package com.campus.service.impl;

import com.campus.entity.Message;
import com.campus.entity.User;
import com.campus.mapper.MessageMapper;
import com.campus.service.MessageService;
import com.campus.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class MessageServiceImpl implements MessageService {

    @Autowired
    private MessageMapper messageMapper;

    @Autowired
    private com.campus.mapper.UserMapper userMapper;

    @Override
    @Transactional
    public Result<?> sendMessage(Long fromUserId, Long toUserId, String content) {
        com.campus.entity.User sender = userMapper.findById(fromUserId);
        if (sender == null) {
            return Result.error("发送者不存在");
        }
        if (sender.getStatus() != 1) {
            return Result.error("账号已被禁用，无法发送消息");
        }
        if (sender.getIsMuted() != null && sender.getIsMuted() == 1) {
            return Result.error("账号已被禁言，无法发送消息");
        }
        Message message = new Message();
        message.setSenderId(fromUserId);
        message.setReceiverId(toUserId);
        message.setContent(content);
        message.setIsRead(0);
        message.setCreateTime(new java.util.Date());
        messageMapper.insert(message);
        return Result.success("发送成功", message);
    }

    @Override
    public Result<?> getConversations(Long userId) {
        List<Message> all = messageMapper.findAllByUserId(userId);
        if (all == null || all.isEmpty()) {
            return Result.success(Collections.emptyList());
        }
        // 时间已倒序：每个会话对方用户首次出现即最新一条
        Map<Long, Message> latestByPeer = new LinkedHashMap<>();
        for (Message m : all) {
            if (m == null || m.getSenderId() == null || m.getReceiverId() == null) {
                continue;
            }
            long other = m.getSenderId().equals(userId) ? m.getReceiverId() : m.getSenderId();
            if (!latestByPeer.containsKey(other)) {
                latestByPeer.put(other, m);
            }
        }
        List<Map<String, Object>> list = new ArrayList<>();
        for (Map.Entry<Long, Message> e : latestByPeer.entrySet()) {
            Long peerId = e.getKey();
            Message latest = e.getValue();
            User u = userMapper.findById(peerId);
            int unread = messageMapper.countUnreadFromUser(userId, peerId);
            Map<String, Object> conv = new HashMap<>();
            conv.put("userId", peerId);
            if (u != null) {
                conv.put("username", u.getUsername());
                conv.put("nickname", u.getNickname());
                conv.put("avatar", u.getAvatar());
                conv.put("userAvatar", u.getAvatar());
                conv.put("role", u.getRole());
            }
            conv.put("lastMessage", latest.getContent());
            conv.put("lastMessageTime", latest.getCreateTime());
            conv.put("unreadCount", unread);
            list.add(conv);
        }
        list.sort((a, b) -> {
            Date t1 = (Date) a.get("lastMessageTime");
            Date t2 = (Date) b.get("lastMessageTime");
            if (t1 == null && t2 == null) return 0;
            if (t1 == null) return 1;
            if (t2 == null) return -1;
            return t2.compareTo(t1);
        });
        return Result.success(list);
    }

    @Override
    public Result<?> getChatHistory(Long userId1, Long userId2) {
        List<Message> messages = messageMapper.findChatHistory(userId1, userId2);
        return Result.success(messages);
    }

    @Override
    @Transactional
    public Result<?> markAsRead(Long userId, Long fromUserId) {
        messageMapper.markAsRead(userId, fromUserId);
        return Result.success("标记已读成功");
    }

    @Override
    public Result<?> getUnreadCount(Long userId) {
        Integer count = messageMapper.countUnread(userId);
        return Result.success(count);
    }

    @Override
    @Transactional
    public Result<?> deleteConversation(Long userId, Long peerId) {
        if (userId == null || peerId == null) {
            return Result.error("参数错误");
        }
        int affected = messageMapper.deleteConversation(userId, peerId);
        return Result.success("删除会话成功", affected);
    }

    @Override
    @Transactional
    public Result<?> clearAll(Long userId) {
        if (userId == null) {
            return Result.error("请先登录");
        }
        int affected = messageMapper.clearAllByUser(userId);
        return Result.success("清空消息成功", affected);
    }

    @Override
    @Transactional
    public Result<?> deleteMessage(Long userId, Long messageId) {
        if (userId == null || messageId == null) {
            return Result.error("参数错误");
        }
        Message message = messageMapper.findById(messageId);
        if (message == null) {
            return Result.error("消息不存在");
        }
        if (!userId.equals(message.getSenderId())) {
            return Result.error("仅可删除自己发送的消息");
        }
        messageMapper.deleteById(messageId);
        return Result.success("删除成功");
    }
}
