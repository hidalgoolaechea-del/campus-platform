package com.campus.service.impl;

import com.campus.entity.StudyRecord;
import com.campus.entity.StudyTask;
import com.campus.mapper.StudyClockMapper;
import com.campus.mapper.StudyRecordMapper;
import com.campus.mapper.StudyTaskMapper;
import com.campus.service.StudyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StudyServiceImpl implements StudyService {

    @Autowired
    private StudyRecordMapper studyRecordMapper;

    @Autowired
    private StudyClockMapper studyClockMapper;

    @Autowired
    private StudyTaskMapper studyTaskMapper;

    @Override
    public Map<String, Object> startPomodoro(Long userId, String studyType) {
        LocalDateTime now = LocalDateTime.now();
        StudyRecord pending = new StudyRecord();
        pending.setUserId(userId);
        pending.setStudyType(normalizeStudyType(studyType));
        pending.setDuration(0);
        pending.setStartTime(now);
        pending.setEndTime(null);
        pending.setCreateTime(now);
        studyRecordMapper.insert(pending);

        Map<String, Object> data = new HashMap<>();
        data.put("recordId", pending.getId());
        data.put("studyType", pending.getStudyType());
        data.put("startedAt", now);
        return data;
    }

    @Override
    public Map<String, Object> endPomodoro(Long userId, Long recordId, Integer duration, String studyType) {
        if (recordId == null) {
            return new HashMap<>();
        }

        StudyRecord pending = studyRecordMapper.selectByIdAndUserId(recordId, userId);
        if (pending == null || pending.getStartTime() == null || pending.getEndTime() != null) {
            return new HashMap<>();
        }

        LocalDateTime endAt = LocalDateTime.now();
        int actualSeconds = Math.max((int) Duration.between(pending.getStartTime(), endAt).getSeconds(), 0);
        int safeDurationSeconds = actualSeconds;

        // 小于1分钟不记入学习统计，防止误触/刷接口导致时长异常
        if (safeDurationSeconds < 60) {
            safeDurationSeconds = 0;
        }

        pending.setStudyType(normalizeStudyType(studyType != null ? studyType : pending.getStudyType()));
        pending.setDuration(safeDurationSeconds);
        pending.setEndTime(endAt);
        // 统计口径统一以 create_time 落到“结束时刻”
        pending.setCreateTime(endAt);
        studyRecordMapper.finalizePomodoroRecord(pending);

        Map<String, Object> data = new HashMap<>();
        data.put("id", pending.getId());
        data.put("recordId", recordId);
        data.put("duration", pending.getDuration());
        data.put("studyType", pending.getStudyType());
        data.put("createTime", pending.getCreateTime());
        return data;
    }

    @Override
    public Map<String, Object> clockIn(Long userId) {
        LocalDate today = LocalDate.now();
        LocalDateTime dayStart = today.atStartOfDay();
        LocalDateTime dayEnd = dayStart.plusDays(1);
        List<StudyRecord> todayRecords = studyRecordMapper.selectByUserIdAndTimeRange(userId, dayStart, dayEnd);
        boolean alreadyClocked = todayRecords.stream().anyMatch(r -> "学习打卡".equals(r.getStudyType()));

        if (!alreadyClocked) {
            StudyRecord clockRecord = new StudyRecord();
            clockRecord.setUserId(userId);
            clockRecord.setStudyType("学习打卡");
            // 打卡仅记录“行为”，不计入学习时长；学习时长只由番茄钟产生
            clockRecord.setDuration(0);
            clockRecord.setStartTime(LocalDateTime.now());
            clockRecord.setEndTime(LocalDateTime.now());
            clockRecord.setCreateTime(LocalDateTime.now());
            studyRecordMapper.insert(clockRecord);
        }

        Map<String, Object> clockInfo = getClockInfo(userId);
        Map<String, Object> data = new HashMap<>();
        data.put("alreadyClocked", alreadyClocked);
        data.put("continuousDays", clockInfo.get("continuousDays"));
        data.put("totalDuration", clockInfo.get("todayDuration"));
        return data;
    }

    @Override
    public Map<String, Object> getClockInfo(Long userId) {
        LocalDate today = LocalDate.now();
        List<StudyRecord> allRecords = studyRecordMapper.selectByUserId(userId);
        List<StudyRecord> clockRecords = allRecords.stream()
                .filter(r -> "学习打卡".equals(r.getStudyType()))
                .collect(Collectors.toList());

        Map<LocalDate, Integer> durationByDay = clockRecords.stream().collect(Collectors.groupingBy(
                r -> r.getCreateTime() == null ? today : r.getCreateTime().toLocalDate(),
                Collectors.summingInt(r -> r.getDuration() == null ? 0 : r.getDuration())
        ));

        boolean isClocked = durationByDay.containsKey(today);
        int continuousDays = 0;
        // 连续天数以“最近一次打卡日期”为基准计算：
        // 这样在新的一天尚未打卡时，仍展示昨天的连续值；当天打卡后自然+1
        if (!durationByDay.isEmpty()) {
            LocalDate latestClockDate = durationByDay.keySet().stream()
                    .max(LocalDate::compareTo)
                    .orElse(today);
            LocalDate cursor = latestClockDate;
            while (durationByDay.containsKey(cursor)) {
                continuousDays++;
                cursor = cursor.minusDays(1);
            }
        }

        List<Map<String, Object>> clockHistory = new ArrayList<>();
        clockRecords.stream()
                .sorted((a, b) -> {
                    LocalDateTime ta = a.getCreateTime() == null ? LocalDateTime.MIN : a.getCreateTime();
                    LocalDateTime tb = b.getCreateTime() == null ? LocalDateTime.MIN : b.getCreateTime();
                    return tb.compareTo(ta);
                })
                .forEach(r -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("id", r.getId());
                    item.put("clockDate", r.getCreateTime());
                    item.put("totalDuration", r.getDuration() == null ? 0 : r.getDuration());
                    clockHistory.add(item);
                });

        Map<String, Object> data = new HashMap<>();
        data.put("lastClockDate", isClocked ? today.toString() : null);
        data.put("continuousDays", continuousDays);
        data.put("isClocked", isClocked);
        // 打卡模块不再提供学习时长，避免影响“今日学习时长”统计
        data.put("todayDuration", 0);
        data.put("clockHistory", clockHistory);
        return data;
    }

    @Override
    public Map<String, Object> getStudyStats(Long userId) {
        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime tomorrowStart = todayStart.plusDays(1);
        LocalDate monday = today.minusDays(today.getDayOfWeek().getValue() - 1L);
        LocalDateTime weekStart = monday.atStartOfDay();
        LocalDateTime monthStart = today.withDayOfMonth(1).atStartOfDay();

        Integer todayDuration = studyRecordMapper.selectDurationByUserAndRange(userId, todayStart, tomorrowStart);
        Integer weekDuration = studyRecordMapper.selectDurationByUserAndRange(userId, weekStart, tomorrowStart);
        Integer monthDuration = studyRecordMapper.selectDurationByUserAndRange(userId, monthStart, tomorrowStart);
        Integer totalDuration = studyRecordMapper.selectTotalDurationByUserId(userId);

        Map<String, Object> data = new HashMap<>();
        data.put("todayDuration", todayDuration == null ? 0 : todayDuration);
        data.put("weekDuration", weekDuration == null ? 0 : weekDuration);
        data.put("monthDuration", monthDuration == null ? 0 : monthDuration);
        data.put("totalDuration", totalDuration == null ? 0 : totalDuration);
        data.put("dailyData7", buildDailyStats(userId, 7));
        data.put("dailyData30", buildDailyStats(userId, 30));
        data.put("dailyData90", buildDailyStats(userId, 90));
        data.put("typeStats", getStudyTypeStats(userId));
        return data;
    }

    @Override
    public List<Map<String, Object>> getStudyTypeStats(Long userId) {
        return buildTypeStats(userId);
    }

    @Override
    public List<StudyRecord> getStudyRecords(Long userId, LocalDate startDate, LocalDate endDate) {
        return studyRecordMapper.selectByUserIdAndTimeRange(userId, startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());
    }

    @Override
    public List<StudyTask> getStudyTasks(Long userId) {
        studyTaskMapper.createTableIfNotExists();
        return studyTaskMapper.selectByUserId(userId);
    }

    @Override
    public StudyTask createStudyTask(Long userId, StudyTask task) {
        studyTaskMapper.createTableIfNotExists();
        StudyTask data = new StudyTask();
        data.setUserId(userId);
        data.setName(task.getName() == null ? "" : task.getName().trim());
        data.setType(normalizeStudyType(task.getType()));
        data.setPlannedDuration(task.getPlannedDuration() == null ? 25 : Math.max(task.getPlannedDuration(), 1));
        data.setCompleted(0);
        data.setCompletedDuration(0);
        data.setCreateTime(LocalDateTime.now());
        data.setUpdateTime(LocalDateTime.now());
        studyTaskMapper.insert(data);
        return data;
    }

    @Override
    public boolean updateStudyTaskStatus(Long userId, Long taskId, Integer completed, Integer completedDuration) {
        studyTaskMapper.createTableIfNotExists();
        StudyTask data = new StudyTask();
        data.setId(taskId);
        data.setUserId(userId);
        data.setCompleted(completed == null ? 0 : (completed > 0 ? 1 : 0));
        data.setCompletedDuration(Math.max(completedDuration == null ? 0 : completedDuration, 0));
        return studyTaskMapper.updateStatus(data) > 0;
    }

    @Override
    public boolean deleteStudyTask(Long userId, Long taskId) {
        studyTaskMapper.createTableIfNotExists();
        return studyTaskMapper.deleteByIdAndUserId(taskId, userId) > 0;
    }

    @Override
    public List<StudyRecord> getWeekRank() {
        LocalDate today = LocalDate.now();
        LocalDateTime weekStart = today.minusDays(today.getDayOfWeek().getValue() - 1L).atStartOfDay();
        LocalDateTime weekEnd = today.plusDays(1).atStartOfDay();
        return studyRecordMapper.selectRankList(weekStart, weekEnd, 5);
    }

    @Override
    public List<StudyRecord> getMonthRank() {
        LocalDate today = LocalDate.now();
        LocalDateTime monthStart = today.withDayOfMonth(1).atStartOfDay();
        LocalDateTime monthEnd = today.plusDays(1).atStartOfDay();
        return studyRecordMapper.selectRankList(monthStart, monthEnd, 5);
    }

    @Override
    public List<StudyRecord> getTotalRank() {
        return studyRecordMapper.selectTotalRankList(5);
    }

    @Override
    public Map<String, Object> getMyRank(Long userId) {
        Map<String, Object> data = new HashMap<>();
        data.put("weekRank", getRankFromList(getWeekRank(), userId));
        data.put("monthRank", getRankFromList(getMonthRank(), userId));
        data.put("totalRank", getRankFromList(getTotalRank(), userId));
        return data;
    }

    private int getRankFromList(List<StudyRecord> list, Long userId) {
        for (int i = 0; i < list.size(); i++) {
            if (userId.equals(list.get(i).getUserId())) {
                return i + 1;
            }
        }
        return -1;
    }

    @Override
    public Map<String, Object> getAdminStudyStats() {
        List<StudyRecord> all = studyRecordMapper.selectAll();
        int totalDuration = all.stream().map(StudyRecord::getDuration).filter(v -> v != null).mapToInt(Integer::intValue).sum();
        long totalUsers = all.stream().map(StudyRecord::getUserId).filter(v -> v != null).distinct().count();

        Map<String, Object> data = new HashMap<>();
        data.put("totalUsers", totalUsers);
        data.put("totalDuration", totalDuration);
        data.put("totalRecords", all.size());
        return data;
    }

    @Override
    public List<StudyRecord> getAdminStudyRecords() {
        return studyRecordMapper.selectAll();
    }

    @Override
    public int generateTestRecords(Long userId, int count) {
        return 0;
    }

    @Override
    public int clearTestRecords(Long userId) {
        return studyRecordMapper.deleteByUserId(userId);
    }

    @Override
    public Map<String, Object> getTestStats(Long userId) {
        Map<String, Object> data = new HashMap<>();
        data.put("totalRecords", studyRecordMapper.selectByUserId(userId).size());
        data.put("totalDuration", studyRecordMapper.selectTotalDurationByUserId(userId));
        return data;
    }

    private List<Map<String, Object>> buildDailyStats(Long userId, int days) {
        LocalDate startDate = LocalDate.now().minusDays(days - 1L);
        LocalDateTime rangeStart = startDate.atStartOfDay();
        LocalDateTime rangeEnd = LocalDate.now().plusDays(1).atStartOfDay();
        List<StudyRecord> records = studyRecordMapper.selectByUserIdAndTimeRange(userId, rangeStart, rangeEnd);

        Map<LocalDate, Integer> grouped = records.stream().collect(Collectors.groupingBy(
                r -> {
                    if (r.getCreateTime() != null) {
                        return r.getCreateTime().toLocalDate();
                    }
                    if (r.getEndTime() != null) {
                        return r.getEndTime().toLocalDate();
                    }
                    if (r.getStartTime() != null) {
                        return r.getStartTime().toLocalDate();
                    }
                    return LocalDate.now();
                },
                Collectors.summingInt(r -> r.getDuration() == null ? 0 : r.getDuration())
        ));

        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            LocalDate date = startDate.plusDays(i);
            Map<String, Object> row = new HashMap<>();
            row.put("date", date.toString());
            row.put("duration", grouped.getOrDefault(date, 0));
            result.add(row);
        }
        return result;
    }

    private List<Map<String, Object>> buildTypeStats(Long userId) {
        List<StudyRecord> rows = studyRecordMapper.selectTypeDurationRowsByUser(userId);
        Map<String, Integer> grouped = new HashMap<>();
        for (StudyRecord rowData : rows) {
            if (rowData == null || rowData.getStudyType() == null) {
                continue;
            }
            String type = rowData.getStudyType().trim();
            if (type.isEmpty() || "null".equalsIgnoreCase(type) || "学习打卡".equals(type)) {
                continue;
            }
            int duration = rowData.getDuration() == null ? 0 : rowData.getDuration();
            grouped.put(type, grouped.getOrDefault(type, 0) + duration);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : grouped.entrySet()) {
            Map<String, Object> row = new HashMap<>();
            row.put("type", entry.getKey());
            row.put("duration", entry.getValue());
            result.add(row);
        }
        return result;
    }

    private String normalizeStudyType(String rawType) {
        if (rawType == null) {
            return "其他学习";
        }
        String type = rawType.trim();
        if (type.isEmpty() || "null".equalsIgnoreCase(type)) {
            return "其他学习";
        }
        if (type.contains("编程") || type.equalsIgnoreCase("coding")) {
            return "编程学习";
        }
        if (type.contains("阅读") || type.contains("复习") || type.equalsIgnoreCase("reading")) {
            return "阅读复习";
        }
        if (type.contains("做题") || type.contains("刷题") || type.equalsIgnoreCase("exercise")) {
            return "做题练习";
        }
        if (type.contains("论文") || type.equalsIgnoreCase("writing")) {
            return "论文写作";
        }
        if (type.contains("打卡")) {
            return "学习打卡";
        }
        if (type.equals("编程学习") || type.equals("阅读复习") || type.equals("做题练习") || type.equals("论文写作") || type.equals("其他学习")) {
            return type;
        }
        return "其他学习";
    }
}