package com.campus.controller;

import com.campus.entity.User;
import com.campus.service.AdminService;
import com.campus.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    
    @Autowired
    private AdminService adminService;
    
    @GetMapping("/statistics")
    public Result<?> getStatistics(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            return Result.error(403, "无权访问");
        }
        return adminService.getStatistics();
    }

    @GetMapping("/dashboard-analytics")
    public Result<?> getDashboardAnalytics(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            return Result.error(403, "无权访问");
        }
        return adminService.getDashboardAnalytics();
    }
    
    @GetMapping("/users")
    public Result<?> getAllUsers(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            return Result.error(403, "无权访问");
        }
        return adminService.getAllUsers();
    }
    
    @PutMapping("/users/{id}")
    public Result<?> updateUser(@PathVariable Long id, @RequestBody User user, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        Long operatorUserId = (Long) request.getAttribute("userId");
        if (!"admin".equals(role)) {
            return Result.error(403, "无权访问");
        }
        return adminService.updateUser(operatorUserId, id, user);
    }
    
    @DeleteMapping("/users/{id}")
    public Result<?> deleteUser(@PathVariable Long id, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            return Result.error(403, "无权访问");
        }
        return adminService.deleteUser(id);
    }
    
    @PutMapping("/users/{id}/muted")
    public Result<?> updateUserMuted(@PathVariable Long id, @RequestBody Map<String, Integer> data, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            return Result.error(403, "无权访问");
        }
        Integer isMuted = data.get("isMuted");
        return adminService.updateUserMuted(id, isMuted);
    }

    @PutMapping("/users/{id}/status")
    public Result<?> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, Integer> data, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            return Result.error(403, "无权访问");
        }
        Integer status = data.get("status");
        return adminService.updateUserStatus(id, status);
    }
    
    @GetMapping("/posts")
    public Result<?> getAdminPostList(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            return Result.error(403, "无权访问");
        }
        return adminService.getAdminPostList();
    }
    
    @PutMapping("/posts/{id}/status")
    public Result<?> updatePostStatus(@PathVariable Long id, @RequestParam Integer status, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            return Result.error(403, "无权访问");
        }
        return adminService.updatePostStatus(id, status);
    }
    
    @DeleteMapping("/posts/{id}")
    public Result<?> adminDeletePost(@PathVariable Long id, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            return Result.error(403, "无权访问");
        }
        return adminService.adminDeletePost(id);
    }
    
    @GetMapping("/goods")
    public Result<?> getAdminGoodsList(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            return Result.error(403, "无权访问");
        }
        return adminService.getAdminGoodsList();
    }
    
    @PutMapping("/goods/{id}/status")
    public Result<?> updateGoodsStatus(@PathVariable Long id, @RequestParam Integer status, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            return Result.error(403, "无权访问");
        }
        return adminService.updateGoodsStatus(id, status);
    }
    
    @DeleteMapping("/goods/{id}")
    public Result<?> adminDeleteGoods(@PathVariable Long id, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            return Result.error(403, "无权访问");
        }
        return adminService.adminDeleteGoods(id);
    }
    
    @GetMapping("/materials")
    public Result<?> getAdminMaterialList(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            return Result.error(403, "无权访问");
        }
        return adminService.getAdminMaterialList();
    }
    
    @PutMapping("/materials/{id}/status")
    public Result<?> updateMaterialStatus(@PathVariable Long id, @RequestParam Integer status, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            return Result.error(403, "无权访问");
        }
        return adminService.updateMaterialStatus(id, status);
    }
    
    @DeleteMapping("/materials/{id}")
    public Result<?> adminDeleteMaterial(@PathVariable Long id, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            return Result.error(403, "无权访问");
        }
        return adminService.adminDeleteMaterial(id);
    }
    
    @GetMapping("/comments")
    public Result<?> getAdminCommentList(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            return Result.error(403, "无权访问");
        }
        return adminService.getAdminCommentList();
    }
    
    @DeleteMapping("/comments/{id}")
    public Result<?> adminDeleteComment(@PathVariable Long id, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            return Result.error(403, "无权访问");
        }
        return adminService.adminDeleteComment(id);
    }

    @PutMapping("/posts/{id}/images")
    public Result<?> updatePostImages(@PathVariable Long id, @RequestParam String images, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            return Result.error(403, "无权访问");
        }
        return adminService.batchUpdatePostImages(id, images);
    }

    @PutMapping("/goods/{id}/images")
    public Result<?> updateGoodsImages(@PathVariable Long id, @RequestParam String images, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            return Result.error(403, "无权访问");
        }
        return adminService.batchUpdateGoodsImages(id, images);
    }

    @GetMapping("/activities")
    public Result<?> getAdminActivityList(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            return Result.error(403, "无权访问");
        }
        return adminService.getAdminActivityList();
    }

    @DeleteMapping("/activities/{id}")
    public Result<?> adminDeleteActivity(@PathVariable Long id, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            return Result.error(403, "无权访问");
        }
        return adminService.adminDeleteActivity(id);
    }

    @GetMapping("/activity-signups")
    public Result<?> getAdminActivitySignups(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            return Result.error(403, "无权访问");
        }
        return adminService.getAdminActivitySignups();
    }

    @DeleteMapping("/activity-signups/{id}")
    public Result<?> adminDeleteActivitySignup(@PathVariable Long id, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            return Result.error(403, "无权访问");
        }
        return adminService.adminDeleteActivitySignup(id);
    }
}
