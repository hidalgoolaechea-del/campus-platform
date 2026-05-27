package com.campus.controller;

import com.campus.service.AICareerService;
import com.campus.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AIController {

    @Autowired
    private AICareerService aiCareerService;

    @PostMapping("/career-evaluate")
    public Result<?> careerEvaluate(@RequestBody Map<String, String> data, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String content = data.get("content");
        if (content == null || content.trim().isEmpty()) {
            return Result.error("请输入测评内容");
        }
        return aiCareerService.analyzeCareer(content);
    }

    @PostMapping("/career-evaluate/public")
    public Result<?> careerEvaluatePublic(@RequestBody Map<String, Object> data) {
        String content = (String) data.get("content");
        if (content == null || content.trim().isEmpty()) {
            return Result.error("请输入测评内容");
        }
        return aiCareerService.analyzeCareerPublic(content);
    }

    @PostMapping("/resume/analyze")
    public Result<?> analyzeResume(@RequestBody Map<String, String> data, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String content = data.get("content");
        if (content == null || content.trim().isEmpty()) {
            return Result.error("请输入简历内容");
        }
        return aiCareerService.analyzeResume(content);
    }

    @PostMapping("/resume/analyze/public")
    public Result<?> analyzeResumePublic(@RequestBody Map<String, String> data) {
        String content = data.get("content");
        if (content == null || content.trim().isEmpty()) {
            return Result.error("请输入简历内容");
        }
        return aiCareerService.analyzeResumePublic(content);
    }

    @PostMapping("/interview/start")
    public Result<?> startInterview(@RequestBody Map<String, String> data, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        String major = data.get("major");
        String targetPosition = data.get("targetPosition");
        return aiCareerService.startInterview(major, targetPosition);
    }

    @PostMapping("/interview/chat")
    public Result<?> chatInterview(@RequestBody Map<String, Object> data, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        String major = (String) data.get("major");
        String targetPosition = (String) data.get("targetPosition");
        @SuppressWarnings("unchecked")
        List<Map<String, String>> chatHistory = (List<Map<String, String>>) data.get("chatHistory");
        String userInput = (String) data.get("userInput");
        return aiCareerService.chatInterview(major, targetPosition, chatHistory, userInput);
    }

    @PostMapping("/interview/evaluate")
    public Result<?> evaluateInterview(@RequestBody Map<String, Object> data, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        String major = (String) data.get("major");
        String targetPosition = (String) data.get("targetPosition");
        @SuppressWarnings("unchecked")
        List<Map<String, String>> chatHistory = (List<Map<String, String>>) data.get("chatHistory");
        return aiCareerService.evaluateInterview(major, targetPosition, chatHistory);
    }
}