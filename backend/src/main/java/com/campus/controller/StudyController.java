package com.campus.controller;

import com.campus.entity.StudyRecord;
import com.campus.entity.StudyTask;
import com.campus.service.StudyService;
import com.campus.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/study")
public class StudyController {

    @Autowired
    private StudyService studyService;

    // 番茄钟相关
    @PostMapping("/pomodoro/start")
    public Result<?> startPomodoro(@RequestBody Map<String, String> data, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        String studyType = data.get("studyType");
        Map<String, Object> result = studyService.startPomodoro(userId, studyType);
        return Result.success(result);
    }

    @PostMapping("/pomodoro/end")
    public Result<?> endPomodoro(@RequestBody Map<String, Object> data, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        Long recordId = Long.valueOf(data.get("recordId").toString());
        Integer duration = Integer.valueOf(data.get("duration").toString());
        String studyType = data.get("studyType") != null ? data.get("studyType").toString() : "其他";
        Map<String, Object> result = studyService.endPomodoro(userId, recordId, duration, studyType);
        return Result.success(result);
    }

    // 打卡相关
    @PostMapping("/clock-in")
    public Result<?> clockIn(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        Map<String, Object> result = studyService.clockIn(userId);
        return Result.success(result);
    }

    @GetMapping("/clock-info")
    public Result<?> getClockInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        Map<String, Object> result = studyService.getClockInfo(userId);
        return Result.success(result);
    }

    // 统计相关
    @GetMapping("/stats")
    public Result<?> getStudyStats(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        Map<String, Object> result = studyService.getStudyStats(userId);
        return Result.success(result);
    }

    @GetMapping("/stats/type")
    public Result<?> getStudyTypeStats(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        return Result.success(studyService.getStudyTypeStats(userId));
    }

    @GetMapping("/records")
    public Result<?> getStudyRecords(
            @RequestParam String startDate, 
            @RequestParam String endDate, 
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);
        List<StudyRecord> records = studyService.getStudyRecords(userId, start, end);
        return Result.success(records);
    }

    @GetMapping("/tasks")
    public Result<?> getStudyTasks(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        return Result.success(studyService.getStudyTasks(userId));
    }

    @PostMapping("/tasks")
    public Result<?> createStudyTask(@RequestBody StudyTask task, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        if (task == null || task.getName() == null || task.getName().trim().isEmpty()) {
            return Result.error("任务名称不能为空");
        }
        return Result.success(studyService.createStudyTask(userId, task));
    }

    @PutMapping("/tasks/{id}/complete")
    public Result<?> updateStudyTaskStatus(@PathVariable Long id, @RequestBody Map<String, Object> data, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        Integer completed = data.get("completed") == null ? 0 : Integer.valueOf(data.get("completed").toString());
        Integer completedDuration = data.get("completedDuration") == null ? 0 : Integer.valueOf(data.get("completedDuration").toString());
        boolean ok = studyService.updateStudyTaskStatus(userId, id, completed, completedDuration);
        return ok ? Result.success("更新成功") : Result.error("更新失败");
    }

    @DeleteMapping("/tasks/{id}")
    public Result<?> deleteStudyTask(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        boolean ok = studyService.deleteStudyTask(userId, id);
        return ok ? Result.success("删除成功") : Result.error("删除失败");
    }

    // 排行榜相关
    @GetMapping("/rank/week")
    public Result<?> getWeekRank() {
        List<StudyRecord> rankList = studyService.getWeekRank();
        return Result.success(rankList);
    }

    @GetMapping("/rank/month")
    public Result<?> getMonthRank() {
        List<StudyRecord> rankList = studyService.getMonthRank();
        return Result.success(rankList);
    }

    @GetMapping("/rank/total")
    public Result<?> getTotalRank() {
        List<StudyRecord> rankList = studyService.getTotalRank();
        return Result.success(rankList);
    }

    @GetMapping("/rank/my")
    public Result<?> getMyRank(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        Map<String, Object> result = studyService.getMyRank(userId);
        return Result.success(result);
    }

    // 测试数据相关（可选）
    @PostMapping("/test/generate")
    public Result<?> generateTestRecords(@RequestParam int count, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        int result = studyService.generateTestRecords(userId, count);
        return Result.success("生成测试数据成功，共" + result + "条记录");
    }

    @DeleteMapping("/test/clear")
    public Result<?> clearTestRecords(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        int result = studyService.clearTestRecords(userId);
        return Result.success("清除测试数据成功，共" + result + "条记录");
    }

    // 管理员相关
    @GetMapping("/admin/stats")
    public Result<?> getAdminStudyStats(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            return Result.error(403, "无权访问");
        }
        Map<String, Object> result = studyService.getAdminStudyStats();
        return Result.success(result);
    }

    @GetMapping("/admin/records")
    public Result<?> getAdminStudyRecords(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            return Result.error(403, "无权访问");
        }
        List<StudyRecord> records = studyService.getAdminStudyRecords();
        return Result.success(records);
    }
}
