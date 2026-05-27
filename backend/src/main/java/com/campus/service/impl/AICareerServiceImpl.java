package com.campus.service.impl;

import com.campus.service.AICareerService;
import com.campus.service.DouBaoAIService;
import com.campus.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class AICareerServiceImpl implements AICareerService {

    @Autowired
    private DouBaoAIService douBaoAIService;

    @Override
    public Result<?> analyzeCareer(String content) {
        try {
            String analysis = douBaoAIService.generateCareerReportFromContent(content);
            return Result.success(analysis);
        } catch (Exception e) {
            return Result.error("AI分析失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> analyzeCareerPublic(String content) {
        try {
            String analysis = douBaoAIService.generateCareerReportFromContent(content);
            return Result.success(analysis);
        } catch (Exception e) {
            return Result.error("AI分析失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> analyzeResume(String content) {
        try {
            String analysis = douBaoAIService.optimizeResume(content);
            return Result.success(analysis);
        } catch (Exception e) {
            return Result.error("简历分析失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> analyzeResumePublic(String content) {
        try {
            String analysis = douBaoAIService.optimizeResume(content);
            return Result.success(analysis);
        } catch (Exception e) {
            return Result.error("简历分析失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> startInterview(String major, String targetPosition) {
        try {
            String question = douBaoAIService.interviewRealChat(major, targetPosition, null, null);
            return Result.success(question);
        } catch (Exception e) {
            return Result.error("面试启动失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> chatInterview(String major, String targetPosition, List<Map<String, String>> chatHistory, String userInput) {
        try {
            String response = douBaoAIService.interviewRealChat(major, targetPosition, chatHistory, userInput);
            return Result.success(response);
        } catch (Exception e) {
            return Result.error("面试对话失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> evaluateInterview(String major, String targetPosition, List<Map<String, String>> chatHistory) {
        try {
            String evaluation = douBaoAIService.generateInterviewEvaluation(major, targetPosition, chatHistory);
            return Result.success(evaluation);
        } catch (Exception e) {
            return Result.error("面试评价失败: " + e.getMessage());
        }
    }
}