package com.campus.mapper;

import com.campus.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CategoryMapper {
    
    Category findById(@Param("id") Long id);
    
    List<Category> findByType(@Param("type") String type);
    
    List<Category> findAll();
    
    int insert(Category category);
    
    int update(Category category);
    
    int deleteById(@Param("id") Long id);
}
