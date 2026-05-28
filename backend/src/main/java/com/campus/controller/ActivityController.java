package com.campus.controller;

import com.campus.entity.CampusActivity;
import com.campus.service.ActivityService;
import com.campus.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/activities")
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    @GetMapping
    public Result<?> list(@RequestParam(required = false) String type,
                          @RequestParam(required = false) String category,
                          @RequestParam(required = false) String status,
                          @RequestParam(required = false) String keyword,
                          @RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "12") Integer pageSize) {
        return activityService.list(type, category, status, keyword, page, pageSize);
    }

    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return activityService.detail(id, userId);
    }

    @PostMapping
    public Result<?> create(@RequestBody CampusActivity activity, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        return activityService.create(activity, userId);
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody CampusActivity activity,
                            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        activity.setId(id);
        return activityService.update(activity, userId);
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        return activityService.delete(id, userId);
    }

    @PostMapping("/{id}/signup")
    public Result<?> signup(@PathVariable Long id, @RequestBody(required = false) java.util.Map<String, String> body,
                            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        String realName = body != null ? body.get("realName") : null;
        String className = body != null ? body.get("className") : null;
        String studentId = body != null ? body.get("studentId") : null;
        return activityService.signup(id, userId, realName, className, studentId);
    }

    @PostMapping("/{id}/cancel")
    public Result<?> cancelSignup(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        return activityService.cancelSignup(id, userId);
    }

    @GetMapping("/my")
    public Result<?> myActivities(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        return activityService.myActivities(userId);
    }

    @GetMapping("/signed")
    public Result<?> signedActivities(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        return activityService.signedActivities(userId);
    }
}
