package com.campus.controller;

import com.campus.service.CategoryService;
import com.campus.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/category")
public class CategoryController {
    
    @Autowired
    private CategoryService categoryService;
    
    @GetMapping("/list")
    public Result<?> list(@RequestParam(required = false) String type) {
        if (type != null && !type.isEmpty()) {
            return categoryService.listByType(type);
        }
        return categoryService.listAll();
    }
}
