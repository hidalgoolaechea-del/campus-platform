package com.campus.controller;

import com.campus.utils.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;

@RestController
@RequestMapping("/api/file")
public class FileController {

    @Value("${upload.path:./uploads}")
    private String uploadPath;

    @Value("${app.public-base-url:}")
    private String publicBaseUrl;

    private String absPath() {
        File dir = new File(uploadPath);
        if (!dir.isAbsolute()) {
            dir = new File(System.getProperty("user.dir"), uploadPath);
        }
        return dir.getAbsolutePath();
    }

    @PostMapping("/upload")
    public Result<?> uploadFile(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        if (file == null || file.isEmpty()) {
            return Result.error(400, "请选择文件");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.trim().isEmpty()) {
            return Result.error(400, "文件名无效");
        }

        String suffix = "";
        int dotIndex = originalFilename.lastIndexOf(".");
        if (dotIndex > 0) {
            suffix = originalFilename.substring(dotIndex).toLowerCase();
        }

        String[] allowedSuffixes = {".jpg", ".jpeg", ".png", ".gif", ".webp"};
        boolean allowed = false;
        for (String allowedSuffix : allowedSuffixes) {
            if (suffix.equals(allowedSuffix)) {
                allowed = true;
                break;
            }
        }

        if (!allowed) {
            return Result.error(400, "只能上传 JPG、PNG、GIF、WebP 格式的图片");
        }

        long maxSize = 10 * 1024 * 1024;
        if (file.getSize() > maxSize) {
            return Result.error(400, "文件大小不能超过 10MB");
        }

        String basePath = absPath();
        File uploadDir = new File(basePath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        String datePath = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
        File dateDir = new File(basePath + File.separator + datePath);
        if (!dateDir.exists()) {
            dateDir.mkdirs();
        }

        String newFilename = UUID.randomUUID().toString().replace("-", "") + suffix;
        String relativePath = datePath + File.separator + newFilename;
        String fullPath = basePath + File.separator + relativePath;

        try {
            file.transferTo(new File(fullPath));

            String baseUrl = resolveBaseUrl(request);
            String fileUrl = baseUrl + "/uploads/" + relativePath.replace("\\", "/");

            Map<String, Object> result = new HashMap<>();
            result.put("url", fileUrl);
            result.put("filename", newFilename);
            result.put("originalFilename", originalFilename);
            result.put("size", file.getSize());

            return Result.success(result);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error(500, "上传失败: " + e.getMessage());
        }
    }

    @PostMapping("/uploads")
    public Result<?> uploadMultipleFiles(@RequestParam("files") MultipartFile[] files, HttpServletRequest request) {
        if (files == null || files.length == 0) {
            return Result.error(400, "请选择文件");
        }

        List<Map<String, Object>> results = new ArrayList<>();

        for (MultipartFile file : files) {
            if (file != null && !file.isEmpty()) {
                Map<String, Object> uploadResult = uploadSingleFile(file, request);
                if (uploadResult != null && uploadResult.containsKey("url")) {
                    results.add(uploadResult);
                }
            }
        }

        if (results.isEmpty()) {
            return Result.error(400, "没有文件上传成功");
        }

        return Result.success(results);
    }

    private Map<String, Object> uploadSingleFile(MultipartFile file, HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();

        try {
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || originalFilename.trim().isEmpty()) {
                return null;
            }

            String suffix = "";
            int dotIndex = originalFilename.lastIndexOf(".");
            if (dotIndex > 0) {
                suffix = originalFilename.substring(dotIndex).toLowerCase();
            }

            String basePath = absPath();
            String datePath = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
            File dateDir = new File(basePath + File.separator + datePath);
            if (!dateDir.exists()) {
                dateDir.mkdirs();
            }

            String newFilename = UUID.randomUUID().toString().replace("-", "") + suffix;
            String relativePath = datePath + File.separator + newFilename;
            String fullPath = basePath + File.separator + relativePath;

            file.transferTo(new File(fullPath));

            String baseUrl = resolveBaseUrl(request);
            result.put("url", baseUrl + "/uploads/" + relativePath.replace("\\", "/"));
            result.put("filename", newFilename);
            result.put("originalFilename", originalFilename);
            result.put("size", file.getSize());

            return result;

        } catch (IOException e) {
            e.printStackTrace();
        }

        return null;
    }

    private String resolveBaseUrl(HttpServletRequest request) {
        if (publicBaseUrl != null && !publicBaseUrl.trim().isEmpty()) {
            return publicBaseUrl.trim().replaceAll("/+$", "");
        }
        if (request != null) {
            String scheme = request.getHeader("X-Forwarded-Proto");
            if (scheme == null || scheme.isEmpty()) {
                scheme = request.getScheme();
            }
            String host = request.getHeader("X-Forwarded-Host");
            if (host == null || host.isEmpty()) {
                host = request.getHeader("Host");
            }
            if (host != null && !host.isEmpty()) {
                return scheme + "://" + host;
            }
        }
        return "http://127.0.0.1:8123";
    }
}
