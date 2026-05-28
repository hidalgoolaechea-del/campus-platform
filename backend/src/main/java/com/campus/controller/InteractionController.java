package com.campus.controller;

import com.campus.service.InteractionService;
import com.campus.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/interactions")
public class InteractionController {

    @Autowired
    private InteractionService interactionService;

    @GetMapping("/summary")
    public Result<?> getSummary(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.error("请先登录");
        return interactionService.getSummary(userId);
    }

    @GetMapping("/likes")
    public Result<?> getLikes(@RequestParam(defaultValue = "1") Integer page,
                              @RequestParam(defaultValue = "20") Integer pageSize,
                              HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.error("请先登录");
        return interactionService.getLikes(userId, page, pageSize);
    }

    @GetMapping("/replies")
    public Result<?> getReplies(@RequestParam(defaultValue = "1") Integer page,
                                @RequestParam(defaultValue = "20") Integer pageSize,
                                HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.error("请先登录");
        return interactionService.getReplies(userId, page, pageSize);
    }

    @GetMapping("/followers")
    public Result<?> getFollowers(@RequestParam(defaultValue = "1") Integer page,
                                  @RequestParam(defaultValue = "20") Integer pageSize,
                                  HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.error("请先登录");
        return interactionService.getFollowers(userId, page, pageSize);
    }
}
