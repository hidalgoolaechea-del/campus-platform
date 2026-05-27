package com.campus.service;

import com.campus.entity.Category;
import com.campus.mapper.CategoryMapper;
import com.campus.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {
    
    @Autowired
    private CategoryMapper categoryMapper;
    
    public Result<?> listByType(String type) {
        List<Category> categories = categoryMapper.findByType(type);
        return Result.success(categories);
    }
    
    public Result<?> listAll() {
        List<Category> categories = categoryMapper.findAll();
        return Result.success(categories);
    }
}
