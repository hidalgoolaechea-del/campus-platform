package com.campus.controller;

import com.campus.entity.Material;
import com.campus.service.MaterialService;
import com.campus.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Map;

@RestController
@RequestMapping("/api/material")
public class MaterialController {

    @Autowired
    private MaterialService materialService;

    @GetMapping
    public Result<?> list(
        @RequestParam(required = false) Long categoryId,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) String fileType,
        @RequestParam(defaultValue = "1") Integer page,
        @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        return materialService.list(categoryId, keyword, fileType, page, pageSize);
    }

    @PostMapping
    public Result<?> create(@RequestBody Material material, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        material.setUserId(userId);
        return materialService.create(material);
    }

    @PostMapping("/upload")
    public Result<?> upload(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        return materialService.uploadFile(file);
    }

    @GetMapping("/my")
    public Result<?> myMaterials(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        return materialService.listByUser(userId);
    }

    @GetMapping("/my/likes")
    public Result<?> myLikes(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        return materialService.listLikedByUser(userId);
    }

    @GetMapping("/my/collects")
    public Result<?> myCollects(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        return materialService.listCollectedByUser(userId);
    }

    @GetMapping("/categories")
    public Result<?> categories() {
        return materialService.categories();
    }

    @GetMapping("/download-file/{id}")
    public void download(@PathVariable Long id, HttpServletResponse response) {
        materialService.download(id, response);
    }

    @GetMapping("/detail/{id}")
    public Result<?> detail(@PathVariable Long id) {
        return materialService.detail(id);
    }

    @PostMapping("/{id}/like")
    public Result<?> like(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        return materialService.like(userId, id);
    }

    @PostMapping("/{id}/collect")
    public Result<?> collect(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        return materialService.collect(userId, id);
    }

    @GetMapping("/{id}/like-status")
    public Result<?> likeStatus(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            java.util.Map<String, Object> data = new java.util.HashMap<>();
            data.put("liked", false);
            return Result.success(data);
        }
        return materialService.likeStatus(userId, id);
    }

    @GetMapping("/{id}/collect-status")
    public Result<?> collectStatus(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            java.util.Map<String, Object> data = new java.util.HashMap<>();
            data.put("collected", false);
            return Result.success(data);
        }
        return materialService.collectStatus(userId, id);
    }

    @PutMapping("/update/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody Material material, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        material.setId(id);
        return materialService.update(material, userId);
    }

    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        return materialService.delete(id, userId);
    }
    
    @GetMapping("/user/{userId}")
    public Result<?> userMaterials(@PathVariable Long userId) {
        return materialService.listByUser(userId);
    }
}
