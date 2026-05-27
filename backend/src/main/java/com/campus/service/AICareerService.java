package com.campus.service;

import com.campus.utils.Result;

import java.util.List;
import java.util.Map;

public interface AICareerService {
    Result<?> analyzeCareer(String content);
    Result<?> analyzeCareerPublic(String content);
    Result<?> analyzeResume(String content);
    Result<?> analyzeResumePublic(String content);
    Result<?> startInterview(String major, String targetPosition);
    Result<?> chatInterview(String major, String targetPosition, List<Map<String, String>> chatHistory, String userInput);
    Result<?> evaluateInterview(String major, String targetPosition, List<Map<String, String>> chatHistory);
}