package com.campus.controller;

import com.campus.entity.Comment;
import com.campus.service.CommentService;
import com.campus.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/comment")
public class CommentController {
    
    @Autowired
    private CommentService commentService;
    
    @GetMapping("/list/{targetType}/{targetId}")
    public Result<?> list(@PathVariable String targetType,
                          @PathVariable Long targetId,
                          @RequestParam(defaultValue = "time") String sort,
                          HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return commentService.listByTarget(targetType, targetId, userId, sort);
    }
    
    @GetMapping("/my")
    public Result<?> myComments(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return commentService.listByUser(userId);
    }
    
    @PostMapping("/create")
    public Result<?> create(@RequestBody Comment comment, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        comment.setUserId(userId);
        return commentService.create(comment);
    }
    
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        if (userId == null) {
            return Result.error("请先登录");
        }
        return commentService.delete(id, userId, role);
    }
    
    @PostMapping("/reply")
    public Result<?> reply(@RequestBody Comment comment, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        comment.setUserId(userId);
        return commentService.reply(comment);
    }

    @PostMapping("/{id}/like")
    public Result<?> like(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        return commentService.toggleLike(id, userId);
    }

    @PostMapping("/like/{id}")
    public Result<?> likeCompat(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        return commentService.toggleLike(id, userId);
    }
}