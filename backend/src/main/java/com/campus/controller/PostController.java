package com.campus.controller;

import com.campus.entity.Post;
import com.campus.service.PostService;
import com.campus.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    @Autowired
    private PostService postService;

    @GetMapping
    public Result<?> list(
        @RequestParam(required = false) Long categoryId,
        @RequestParam(required = false) String keyword,
        @RequestParam(defaultValue = "1") Integer page,
        @RequestParam(defaultValue = "12") Integer pageSize
    ) {
        return postService.list(categoryId, keyword, page, pageSize);
    }

    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return postService.detail(id, userId);
    }

    @GetMapping("/hot")
    public Result<?> hot(@RequestParam(defaultValue = "5") Integer limit) {
        return postService.hot(limit);
    }

    @GetMapping("/my")
    public Result<?> myPosts(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("未登录");
        }
        return postService.listByUser(userId);
    }

    @GetMapping("/likes")
    public Result<?> myLikes(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("未登录");
        }
        return postService.listLikedByUser(userId);
    }

    @GetMapping("/collects")
    public Result<?> myCollects(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("未登录");
        }
        return postService.listCollectedByUser(userId);
    }

    @GetMapping("/user/{userId}")
    public Result<?> userPosts(@PathVariable Long userId) {
        return postService.listByUser(userId);
    }

    @PostMapping
    public Result<?> create(@RequestBody Post post, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("未登录");
        }
        post.setUserId(userId);
        return postService.create(post);
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody Post post, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("未登录");
        }
        post.setId(id);
        return postService.updateByUser(post, userId);
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("未登录");
        }
        return postService.delete(id, userId);
    }

    @PostMapping("/{id}/like")
    public Result<?> like(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("未登录");
        }
        return postService.like(userId, id);
    }

    @PostMapping("/{id}/collect")
    public Result<?> collect(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("未登录");
        }
        return postService.collect(userId, id);
    }
}
