package com.campus.service;

import com.campus.entity.StudyRecord;
import com.campus.entity.StudyRank;
import com.campus.entity.StudyClock;
import com.campus.entity.StudyTask;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface StudyService {
    // 番茄钟相关
    Map<String, Object> startPomodoro(Long userId, String studyType);
    Map<String, Object> endPomodoro(Long userId, Long recordId, Integer duration, String studyType);
    
    // 打卡相关
    Map<String, Object> clockIn(Long userId);
    Map<String, Object> getClockInfo(Long userId);
    
    // 统计相关
    Map<String, Object> getStudyStats(Long userId);
    List<Map<String, Object>> getStudyTypeStats(Long userId);
    List<StudyRecord> getStudyRecords(Long userId, LocalDate startDate, LocalDate endDate);
    List<StudyTask> getStudyTasks(Long userId);
    StudyTask createStudyTask(Long userId, StudyTask task);
    boolean updateStudyTaskStatus(Long userId, Long taskId, Integer completed, Integer completedDuration);
    boolean deleteStudyTask(Long userId, Long taskId);
    
    // 排行榜相关
    List<StudyRecord> getWeekRank();
    List<StudyRecord> getMonthRank();
    List<StudyRecord> getTotalRank();
    Map<String, Object> getMyRank(Long userId);
    
    // 管理员相关
    Map<String, Object> getAdminStudyStats();
    List<StudyRecord> getAdminStudyRecords();
    
    // 测试数据相关
    int generateTestRecords(Long userId, int count);
    int clearTestRecords(Long userId);
    Map<String, Object> getTestStats(Long userId);
}