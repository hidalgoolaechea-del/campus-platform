package com.campus.service.impl;

import com.campus.entity.Category;
import com.campus.entity.Material;
import com.campus.mapper.CategoryMapper;
import com.campus.mapper.MaterialCollectMapper;
import com.campus.mapper.MaterialLikeMapper;
import com.campus.mapper.MaterialMapper;
import com.campus.mapper.CommentMapper;
import com.campus.service.MaterialService;
import com.campus.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class MaterialServiceImpl implements MaterialService {
    private static final String TYPE_MATERIAL = "material";

    @Autowired
    private MaterialMapper materialMapper;

    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private MaterialLikeMapper materialLikeMapper;
    @Autowired
    private MaterialCollectMapper materialCollectMapper;
    @Autowired
    private CommentMapper commentMapper;

    @Override
    public Result<?> list(Long categoryId, String keyword, String fileType, Integer page, Integer pageSize) {
        ensureMaterialSchema();
        ensureMaterialEngagementSchema();
        Integer offset = (page - 1) * pageSize;
        List<Material> materials = materialMapper.findList(categoryId, keyword, fileType, offset, pageSize);
        materials.forEach(this::refreshMaterialCounters);
        Integer total = materialMapper.countList(categoryId, keyword, fileType);
        Map<String, Object> data = new HashMap<>();
        data.put("list", materials);
        data.put("total", total);
        return Result.success(data);
    }

    @Override
    public Result<?> detail(Long id) {
        ensureMaterialSchema();
        ensureMaterialEngagementSchema();
        Material material = materialMapper.findById(id);
        if (material == null) {
            return Result.error("资料不存在");
        }
        materialMapper.incrementDownloadCount(id);
        material.setDownloadCount((material.getDownloadCount() == null ? 0 : material.getDownloadCount()) + 1);
        refreshMaterialCounters(material);
        return Result.success(material);
    }

    @Override
    @Transactional
    public Result<?> create(Material material) {
        ensureMaterialSchema();
        material.setViewCount(0);
        material.setDownloadCount(0);
        material.setLikeCount(0);
        material.setCollectCount(0);
        material.setStatus("1");
        materialMapper.insert(material);
        return Result.success("发布成功", material);
    }

    @Override
    @Transactional
    public Result<?> update(Material material, Long userId) {
        Material existMaterial = materialMapper.findById(material.getId());
        if (existMaterial == null) {
            return Result.error("资料不存在");
        }
        if (!existMaterial.getUserId().equals(userId)) {
            return Result.error("无权修改");
        }
        materialMapper.update(material);
        return Result.success("更新成功");
    }

    @Override
    @Transactional
    public Result<?> delete(Long id, Long userId) {
        Material material = materialMapper.findById(id);
        if (material == null) {
            return Result.error("资料不存在");
        }
        if (!material.getUserId().equals(userId)) {
            return Result.error("无权删除");
        }
        materialLikeMapper.deleteByMaterialId(id);
        materialCollectMapper.deleteByMaterialId(id);
        commentMapper.deleteByTarget("material", id);
        materialMapper.deleteById(id);
        return Result.success("删除成功");
    }

    @Value("${upload.path}")
    private String uploadPath;

    private String absPath() {
        java.io.File dir = new java.io.File(uploadPath);
        if (!dir.isAbsolute()) {
            dir = new java.io.File(System.getProperty("user.dir"), uploadPath);
        }
        return dir.getAbsolutePath();
    }

    @Override
    public Result<?> uploadFile(MultipartFile file) {
        try {
            ensureMaterialSchema();
            if (file.isEmpty()) {
                return Result.error("文件为空");
            }
            
            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || originalFilename.isEmpty()) {
                return Result.error("文件名为空");
            }
            
            // 校验文件大小（50MB限制）
            long maxSize = 50 * 1024 * 1024;
            if (file.getSize() > maxSize) {
                return Result.error("文件大小超过限制（最大50MB）");
            }
            
            // 校验文件后缀
            String[] allowedExtensions = {"pdf", "docx", "pptx", "doc", "ppt", "txt", "xlsx", "xls"};
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
            boolean isValidExtension = false;
            for (String ext : allowedExtensions) {
                if (ext.equals(fileExtension)) {
                    isValidExtension = true;
                    break;
                }
            }
            if (!isValidExtension) {
                return Result.error("不支持的文件类型，请上传PDF、Word、PowerPoint、Excel或TXT文件");
            }
            
            // 校验MIME类型
            String contentType = file.getContentType();
            String[] allowedContentTypes = {
                "application/pdf",
                "application/msword",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                "application/vnd.ms-powerpoint",
                "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                "text/plain",
                "application/vnd.ms-excel",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            };
            boolean isValidContentType = false;
            for (String type : allowedContentTypes) {
                if (type.equals(contentType)) {
                    isValidContentType = true;
                    break;
                }
            }
            if (!isValidContentType) {
                return Result.error("文件类型不匹配，请检查文件格式");
            }
            
            // 生成唯一文件名
            String filename = System.currentTimeMillis() + "_" + originalFilename;
            
            // 构建文件保存路径
            String basePath = absPath();
            java.io.File dir = new java.io.File(basePath);
            System.out.println("Upload directory: " + dir.getAbsolutePath());
            if (!dir.exists()) {
                boolean created = dir.mkdirs();
                System.out.println("Directory created: " + created);
            }

            // 保存文件
            java.io.File dest = new java.io.File(basePath + "/" + filename);
            System.out.println("File path: " + dest.getAbsolutePath());
            file.transferTo(dest);
            System.out.println("File transferred successfully");
            
            // 构建文件URL
            String fileUrl = "/uploads/" + filename;
            
            // 构建返回数据
            Map<String, Object> fileInfo = new HashMap<>();
            fileInfo.put("filename", originalFilename);
            fileInfo.put("fileUrl", fileUrl);
            fileInfo.put("fileType", fileExtension);
            fileInfo.put("fileSize", file.getSize());
            
            return Result.success("文件上传成功", fileInfo);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> listByUser(Long userId) {
        ensureMaterialSchema();
        ensureMaterialEngagementSchema();
        List<Material> materials = materialMapper.findByUserId(userId);
        materials.forEach(this::refreshMaterialCounters);
        return Result.success(materials);
    }

    @Override
    @Transactional
    public Result<?> like(Long userId, Long materialId) {
        ensureMaterialSchema();
        ensureMaterialEngagementSchema();
        Material material = materialMapper.findById(materialId);
        if (material == null) return Result.error("资料不存在");
        Object liked = materialLikeMapper.findByUserAndMaterial(userId, materialId, TYPE_MATERIAL);
        boolean likedNow;
        if (liked != null) {
            materialLikeMapper.delete(userId, materialId, TYPE_MATERIAL);
            likedNow = false;
        } else {
            materialLikeMapper.insert(userId, materialId, TYPE_MATERIAL);
            likedNow = true;
        }
        int exactLikeCount = materialLikeMapper.countByMaterialId(materialId, TYPE_MATERIAL);
        materialMapper.updateLikeCount(materialId, exactLikeCount);
        Map<String, Object> data = new HashMap<>();
        data.put("liked", likedNow);
        data.put("likeCount", exactLikeCount);
        return Result.success(likedNow ? "点赞成功" : "取消点赞", data);
    }

    @Override
    @Transactional
    public Result<?> collect(Long userId, Long materialId) {
        ensureMaterialSchema();
        ensureMaterialEngagementSchema();
        Material material = materialMapper.findById(materialId);
        if (material == null) return Result.error("资料不存在");
        Object collected = materialCollectMapper.findByUserAndMaterial(userId, materialId, TYPE_MATERIAL);
        boolean collectedNow;
        if (collected != null) {
            materialCollectMapper.delete(userId, materialId, TYPE_MATERIAL);
            collectedNow = false;
        } else {
            materialCollectMapper.insert(userId, materialId, TYPE_MATERIAL);
            collectedNow = true;
        }
        int exactCollectCount = materialCollectMapper.countByMaterialId(materialId, TYPE_MATERIAL);
        materialMapper.updateCollectCount(materialId, exactCollectCount);
        Map<String, Object> data = new HashMap<>();
        data.put("collected", collectedNow);
        data.put("collectCount", exactCollectCount);
        return Result.success(collectedNow ? "收藏成功" : "取消收藏", data);
    }

    @Override
    public Result<?> likeStatus(Long userId, Long materialId) {
        ensureMaterialSchema();
        ensureMaterialEngagementSchema();
        Map<String, Object> data = new HashMap<>();
        data.put("liked", materialLikeMapper.findByUserAndMaterial(userId, materialId, TYPE_MATERIAL) != null);
        return Result.success(data);
    }

    @Override
    public Result<?> collectStatus(Long userId, Long materialId) {
        ensureMaterialSchema();
        ensureMaterialEngagementSchema();
        Map<String, Object> data = new HashMap<>();
        data.put("collected", materialCollectMapper.findByUserAndMaterial(userId, materialId, TYPE_MATERIAL) != null);
        return Result.success(data);
    }

    @Override
    public Result<?> listLikedByUser(Long userId) {
        ensureMaterialSchema();
        ensureMaterialEngagementSchema();
        List<java.util.Map<String, Object>> likes = materialLikeMapper.findByUserId(userId, TYPE_MATERIAL);
        List<Material> materials = new java.util.ArrayList<>();
        Set<Long> seenMaterialIds = new HashSet<>();
        for (java.util.Map<String, Object> row : likes) {
            Object materialIdObj = extractMaterialId(row);
            if (materialIdObj == null) continue;
            Long materialId = Long.valueOf(String.valueOf(materialIdObj));
            if (!seenMaterialIds.add(materialId)) {
                continue;
            }
            Material material = materialMapper.findById(materialId);
            if (material != null) {
                refreshMaterialCounters(material);
                materials.add(material);
            }
        }
        return Result.success(materials);
    }

    @Override
    public Result<?> listCollectedByUser(Long userId) {
        ensureMaterialSchema();
        ensureMaterialEngagementSchema();
        List<java.util.Map<String, Object>> collects = materialCollectMapper.findByUserId(userId, TYPE_MATERIAL);
        List<Material> materials = new java.util.ArrayList<>();
        Set<Long> seenMaterialIds = new HashSet<>();
        for (java.util.Map<String, Object> row : collects) {
            Object materialIdObj = extractMaterialId(row);
            if (materialIdObj == null) continue;
            Long materialId = Long.valueOf(String.valueOf(materialIdObj));
            if (!seenMaterialIds.add(materialId)) {
                continue;
            }
            Material material = materialMapper.findById(materialId);
            if (material != null) {
                refreshMaterialCounters(material);
                materials.add(material);
            }
        }
        return Result.success(materials);
    }

    @Override
    public Result<?> categories() {
        List<Category> categories = categoryMapper.findAll();
        return Result.success(categories);
    }

    @Override
    public void download(Long id, javax.servlet.http.HttpServletResponse response) {
        try {
            ensureMaterialSchema();
            System.out.println("开始下载资料，ID: " + id);
            
            // 获取资料信息
            Material material = materialMapper.findById(id);
            if (material == null) {
                System.out.println("资料不存在，ID: " + id);
                response.setStatus(404);
                response.getWriter().write("资料不存在");
                return;
            }
            
            System.out.println("获取到资料信息: " + material.getTitle());
            System.out.println("文件URL: " + material.getFileUrl());
            System.out.println("原始文件名: " + material.getFilename());
            
            // 构建文件路径
            String fileUrl = material.getFileUrl();
            if (fileUrl == null || fileUrl.isEmpty()) {
                System.out.println("文件URL为空");
                response.setStatus(404);
                response.getWriter().write("文件URL为空");
                return;
            }
            
            String filename = fileUrl.substring(fileUrl.lastIndexOf("/") + 1);
            System.out.println("提取的文件名: " + filename);
            
            String filePath = absPath() + "/" + filename;
            System.out.println("文件完整路径: " + filePath);
            
            java.io.File file = new java.io.File(filePath);
            
            // 检查文件是否存在
            if (!file.exists()) {
                System.out.println("文件不存在: " + filePath);
                response.setStatus(404);
                response.getWriter().write("文件不存在");
                return;
            }
            
            System.out.println("文件存在，大小: " + file.length() + " bytes");
            
            // 设置响应头
            response.setContentType("application/octet-stream");
            String originalFilename = material.getFilename();
            if (originalFilename == null) {
                originalFilename = filename;
            }
            // 处理中文文件名乱码
            String encodedFilename = java.net.URLEncoder.encode(originalFilename, "UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encodedFilename);
            response.setContentLengthLong(file.length());
            
            // 读取文件并写入响应流
            System.out.println("开始读取文件并写入响应流");
            try (java.io.FileInputStream fis = new java.io.FileInputStream(file);
                 javax.servlet.ServletOutputStream sos = response.getOutputStream()) {
                byte[] buffer = new byte[1024 * 1024]; // 1MB buffer
                int bytesRead;
                while ((bytesRead = fis.read(buffer)) != -1) {
                    sos.write(buffer, 0, bytesRead);
                }
                sos.flush();
                System.out.println("文件写入完成");
            }
            
            // 增加下载计数
            materialMapper.incrementDownloadCount(id);
            System.out.println("下载计数增加成功");
            
        } catch (Exception e) {
            e.printStackTrace();
            try {
                response.setStatus(500);
                response.getWriter().write("下载失败: " + e.getMessage());
                System.out.println("下载失败: " + e.getMessage());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    private void refreshMaterialCounters(Material material) {
        ensureMaterialEngagementSchema();
        if (material == null || material.getId() == null) {
            return;
        }
        material.setLikeCount(materialLikeMapper.countByMaterialId(material.getId(), TYPE_MATERIAL));
        material.setCollectCount(materialCollectMapper.countByMaterialId(material.getId(), TYPE_MATERIAL));
        material.setCommentCount(commentMapper.countByTarget("material", material.getId()));
    }

    private void ensureMaterialEngagementSchema() {
        materialLikeMapper.ensureTypeColumn();
        materialLikeMapper.backfillType();
        materialLikeMapper.ensureUniqueIndex();
        materialCollectMapper.ensureTypeColumn();
        materialCollectMapper.backfillType();
        materialCollectMapper.ensureUniqueIndex();
    }

    private void ensureMaterialSchema() {
        // Some environments may not have applied schema.sql yet; ensure base table exists first.
        materialMapper.ensureMaterialTableExists();
        materialMapper.ensureFilenameColumn();
        materialMapper.ensureCoverImageColumn();
    }

    private Object extractMaterialId(Map<String, Object> row) {
        if (row == null) {
            return null;
        }
        Object id = row.get("materialId");
        if (id == null) id = row.get("material_id");
        if (id == null) id = row.get("MATERIAL_ID");
        return id;
    }
}
