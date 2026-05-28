package com.campus.controller;

import com.campus.service.ResumeService;
import com.campus.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/resume")
public class ResumeController {

    @Autowired
    private ResumeService resumeService;

    @PostMapping("/upload")
    public Result<?> uploadResume(@RequestParam("file") MultipartFile file) {
        try {
            String extractedText = resumeService.extractText(file);
            Map<String, String> result = new HashMap<>();
            result.put("text", extractedText);
            result.put("filename", file.getOriginalFilename());
            return Result.success("文本提取成功", result);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("文件解析失败: " + e.getMessage());
        }
    }

    @PostMapping("/analyze")
    public Result<?> analyzeResume(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "targetPosition", required = false) String targetPosition) {
        try {
            String extractedText = resumeService.extractText(file);
            String analysis = resumeService.analyzeResume(extractedText, targetPosition);
            Map<String, String> result = new HashMap<>();
            result.put("text", extractedText);
            result.put("analysis", analysis);
            result.put("filename", file.getOriginalFilename());
            return Result.success("简历分析成功", result);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("简历分析失败: " + e.getMessage());
        }
    }
}
