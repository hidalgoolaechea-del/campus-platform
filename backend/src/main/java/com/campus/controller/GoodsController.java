package com.campus.controller;

import com.campus.entity.Goods;
import com.campus.service.GoodsService;
import com.campus.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/goods")
public class GoodsController {

    @Autowired
    private GoodsService goodsService;

    @GetMapping("/list")
    public Result<?> list(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return goodsService.list(categoryId, keyword, page, pageSize);
    }

    @GetMapping("/detail/{id}")
    public Result<?> detail(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return goodsService.detail(id, userId);
    }

    @GetMapping("/my")
    public Result<?> myGoods(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录，请先登录");
        }
        return goodsService.listByUser(userId);
    }

    @GetMapping("/collects")
    public Result<?> myCollects(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("未登录");
        }
        return goodsService.listCollectedByUser(userId);
    }

    @GetMapping("/likes")
    public Result<?> myLikes(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("未登录");
        }
        return goodsService.listLikedByUser(userId);
    }

    @GetMapping("/user/{userId}")
    public Result<?> userGoods(@PathVariable Long userId) {
        return goodsService.listByUser(userId);
    }

    @PostMapping("/create")
    public Result<?> create(@RequestBody Goods goods, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录，请先登录");
        }
        goods.setUserId(userId);
        return goodsService.create(goods);
    }

    @PutMapping("/update")
    public Result<?> update(@RequestBody Goods goods, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录，请先登录");
        }
        return goodsService.updateByUser(goods, userId);
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录，请先登录");
        }
        return goodsService.delete(id, userId);
    }

    @PostMapping("/collect/{id}")
    public Result<?> collect(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录，请先登录");
        }
        return goodsService.collect(userId, id);
    }

    @PostMapping("/{id}/like")
    public Result<?> like(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("未登录");
        }
        return goodsService.like(userId, id);
    }

    @GetMapping("/admin/list")
    public Result<?> adminList(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            return Result.error(403, "无权访问");
        }
        return Result.success(goodsService.listAll());
    }

    @PutMapping("/admin/status/{id}")
    public Result<?> adminUpdateStatus(@PathVariable Long id, @RequestParam Integer status, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            return Result.error(403, "无权操作");
        }
        return goodsService.updateStatus(id, status);
    }

    @DeleteMapping("/admin/{id}")
    public Result<?> adminDelete(@PathVariable Long id, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            return Result.error(403, "无权操作");
        }
        return goodsService.adminDelete(id);
    }
}
