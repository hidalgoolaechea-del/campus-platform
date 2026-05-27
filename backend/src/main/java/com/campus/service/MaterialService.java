package com.campus.service;

import com.campus.entity.Material;
import com.campus.utils.Result;
import org.springframework.web.multipart.MultipartFile;

public interface MaterialService {
    Result<?> list(Long categoryId, String keyword, String fileType, Integer page, Integer pageSize);
    Result<?> detail(Long id);
    Result<?> create(Material material);
    Result<?> update(Material material, Long userId);
    Result<?> delete(Long id, Long userId);
    Result<?> uploadFile(MultipartFile file);
    Result<?> listByUser(Long userId);
    Result<?> like(Long userId, Long materialId);
    Result<?> collect(Long userId, Long materialId);
    Result<?> likeStatus(Long userId, Long materialId);
    Result<?> collectStatus(Long userId, Long materialId);
    Result<?> listLikedByUser(Long userId);
    Result<?> listCollectedByUser(Long userId);
    Result<?> categories();
    void download(Long id, javax.servlet.http.HttpServletResponse response);
}
