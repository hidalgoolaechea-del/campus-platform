package com.campus.controller;

import com.campus.service.MessageService;
import com.campus.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/api/message")
public class MessageController {

    @Autowired
    private MessageService messageService;

    @PostMapping("/send")
    public Result<?> sendMessage(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Long senderId = (Long) request.getAttribute("userId");
        Long receiverId = Long.valueOf(params.get("receiverId").toString());
        String content = params.get("content").toString();
        return messageService.sendMessage(senderId, receiverId, content);
    }

    @GetMapping("/conversations")
    public Result<?> getConversations(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return messageService.getConversations(userId);
    }

    @GetMapping("/history/{userId}")
    public Result<?> getChatHistory(@PathVariable Long userId, HttpServletRequest request) {
        Long myUserId = (Long) request.getAttribute("userId");
        return messageService.getChatHistory(myUserId, userId);
    }

    @PutMapping("/read/{userId}")
    public Result<?> markAsRead(@PathVariable Long userId, HttpServletRequest request) {
        Long myUserId = (Long) request.getAttribute("userId");
        return messageService.markAsRead(myUserId, userId);
    }

    @GetMapping("/unread-count")
    public Result<?> getUnreadCount(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return messageService.getUnreadCount(userId);
    }

    @DeleteMapping("/conversation/{userId}")
    public Result<?> deleteConversation(@PathVariable Long userId, HttpServletRequest request) {
        Long myUserId = (Long) request.getAttribute("userId");
        return messageService.deleteConversation(myUserId, userId);
    }

    @DeleteMapping("/clear")
    public Result<?> clearAll(HttpServletRequest request) {
        Long myUserId = (Long) request.getAttribute("userId");
        return messageService.clearAll(myUserId);
    }

    @DeleteMapping("/item/{id}")
    public Result<?> deleteMessage(@PathVariable Long id, HttpServletRequest request) {
        Long myUserId = (Long) request.getAttribute("userId");
        return messageService.deleteMessage(myUserId, id);
    }
}