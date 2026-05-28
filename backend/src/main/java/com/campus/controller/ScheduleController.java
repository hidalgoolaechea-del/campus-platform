package com.campus.controller;

import com.campus.entity.ScheduleCourse;
import com.campus.service.DouBaoAIService;
import com.campus.service.ScheduleService;
import com.campus.utils.Result;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/schedule")
public class ScheduleController {

    @Autowired
    private ScheduleService scheduleService;

    @Autowired
    private DouBaoAIService douBaoAIService;

    @GetMapping
    public Result<?> list(@RequestParam(required = false) Integer week, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        return scheduleService.listByUser(userId, week);
    }

    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        return scheduleService.detail(id, userId);
    }

    @PostMapping
    public Result<?> create(@RequestBody ScheduleCourse course, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        return scheduleService.create(course, userId);
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody ScheduleCourse course, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        course.setId(id);
        return scheduleService.update(course, userId);
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        return scheduleService.delete(id, userId);
    }

    @PostMapping("/ocr")
    public Result<?> ocrImport(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        if (file.isEmpty()) {
            return Result.error("请上传图片文件");
        }
        String contentType = file.getContentType();
        String filename = file.getOriginalFilename() != null ? file.getOriginalFilename().toLowerCase() : "";
        if (contentType == null || (!contentType.startsWith("image/") && !contentType.equals("application/pdf"))) {
            return Result.error("仅支持图片或PDF文件");
        }
        try {
            List<Map<String, Object>> courses = new ArrayList<>();
            String rawResponse = null;
            String ocrText = null;

            if (contentType.equals("application/pdf") || filename.endsWith(".pdf")) {
                ocrText = extractTextFromPdf(file.getInputStream());
                rawResponse = douBaoAIService.parseScheduleFromText(ocrText);
                courses = douBaoAIService.parseScheduleCourses(rawResponse);
            } else {
                String base64 = Base64.getEncoder().encodeToString(file.getBytes());
                String mimeType = contentType != null ? contentType : "image/png";

                rawResponse = douBaoAIService.parseScheduleFromImageDirect(base64, mimeType);
                courses = douBaoAIService.parseScheduleCourses(rawResponse);
            }

            if (courses.isEmpty()) {
                return Result.error("未能从图片中识别出课程信息，请上传更清晰、完整的课表截图");
            }

            Map<String, Object> result = new HashMap<>();
            result.put("raw", rawResponse);
            result.put("ocrText", ocrText);
            result.put("courses", courses);
            return Result.success("识别完成", result);
        } catch (Exception e) {
            return Result.error("图片识别失败: " + e.getMessage());
        }
    }

    private String extractTextFromPdf(InputStream inputStream) throws Exception {
        try (PDDocument document = PDDocument.load(inputStream)) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            String text = stripper.getText(document);
            if (text == null || text.trim().isEmpty()) {
                throw new RuntimeException("PDF文件中未检测到文字内容，请上传包含可提取文字的课表PDF或改用图片");
            }
            return text.trim();
        }
    }
}
