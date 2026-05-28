package com.campus.service;

import com.campus.entity.ActivitySignup;
import com.campus.entity.CampusActivity;
import com.campus.mapper.ActivitySignupMapper;
import com.campus.mapper.CampusActivityMapper;
import com.campus.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ActivityService {

    @Autowired
    private CampusActivityMapper activityMapper;

    @Autowired
    private ActivitySignupMapper signupMapper;

    public Result<?> list(String type, String category, String status, String keyword, Integer page, Integer pageSize) {
        int offset = (page - 1) * pageSize;
        List<CampusActivity> list = activityMapper.findList(type, category, status, keyword, offset, pageSize);
        autoUpdateStatus(list);
        int total = activityMapper.countList(type, category, status, keyword);
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("total", total);
        data.put("page", page);
        data.put("pageSize", pageSize);
        return Result.success(data);
    }

    public Result<?> detail(Long activityId, Long userId) {
        CampusActivity activity = activityMapper.findById(activityId);
        if (activity == null) {
            return Result.error("活动不存在");
        }
        autoUpdateStatus(activity);
        activityMapper.incrementViewCount(activityId);
        activity.setViewCount(activity.getViewCount() != null ? activity.getViewCount() + 1 : 1);

        Map<String, Object> data = new HashMap<>();
        data.put("activity", activity);

        if (userId != null) {
            ActivitySignup signup = signupMapper.findByActivityIdAndUserId(activityId, userId);
            data.put("isSignedUp", signup != null);
        } else {
            data.put("isSignedUp", false);
        }

        return Result.success(data);
    }

    @Transactional
    public Result<?> create(CampusActivity activity, Long userId) {
        Result<?> validation = validateActivityTimes(activity);
        if (validation != null) {
            return validation;
        }
        activity.setUserId(userId);
        activity.setViewCount(0);
        activity.setCurrentParticipants(0);
        if (activity.getStatus() == null) {
            activity.setStatus("upcoming");
        }
        if (activity.getType() == null) {
            activity.setType("activity");
        }
        if (activity.getCategory() == null) {
            activity.setCategory("other");
        }
        if (activity.getMaxParticipants() == null) {
            activity.setMaxParticipants(0);
        }
        activityMapper.insert(activity);
        return Result.success("创建成功", activity);
    }

    @Transactional
    public Result<?> update(CampusActivity activity, Long userId) {
        CampusActivity exist = activityMapper.findById(activity.getId());
        if (exist == null) {
            return Result.error("活动不存在");
        }
        if (!exist.getUserId().equals(userId)) {
            return Result.error("无权修改");
        }
        Result<?> validation = validateActivityTimes(activity);
        if (validation != null) {
            return validation;
        }
        activityMapper.update(activity);
        return Result.success("更新成功");
    }

    @Transactional
    public Result<?> delete(Long id, Long userId) {
        CampusActivity activity = activityMapper.findById(id);
        if (activity == null) {
            return Result.error("活动不存在");
        }
        if (!activity.getUserId().equals(userId)) {
            return Result.error("无权删除");
        }
        signupMapper.deleteByActivityId(id);
        activityMapper.deleteById(id);
        return Result.success("删除成功");
    }

    @Transactional
    public Result<?> signup(Long activityId, Long userId, String realName, String className, String studentId) {
        CampusActivity activity = activityMapper.findById(activityId);
        if (activity == null) {
            return Result.error("活动不存在");
        }
        if (!"upcoming".equals(activity.getStatus()) && !"ongoing".equals(activity.getStatus())) {
            return Result.error("活动不在报名期");
        }
        if (activity.getSignupDeadline() != null && activity.getSignupDeadline().isBefore(LocalDateTime.now())) {
            return Result.error("报名已截止");
        }
        if (activity.getMaxParticipants() != null && activity.getMaxParticipants() > 0) {
            if (activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
                return Result.error("名额已满");
            }
        }
        ActivitySignup existing = signupMapper.findByActivityIdAndUserId(activityId, userId);
        if (existing != null) {
            return Result.error("您已报名");
        }

        Result<?> validation = validateSignupInfo(realName, className, studentId);
        if (validation != null) {
            return validation;
        }

        ActivitySignup signup = new ActivitySignup();
        signup.setActivityId(activityId);
        signup.setUserId(userId);
        signup.setRealName(realName.trim());
        signup.setClassName(className.trim());
        signup.setStudentId(studentId.trim());
        signup.setStatus("joined");
        signupMapper.insert(signup);
        activityMapper.incrementParticipants(activityId);
        return Result.success("报名成功");
    }

    @Transactional
    public Result<?> cancelSignup(Long activityId, Long userId) {
        ActivitySignup signup = signupMapper.findByActivityIdAndUserId(activityId, userId);
        if (signup == null) {
            return Result.error("您尚未报名");
        }
        signupMapper.updateStatus(signup.getId(), "cancelled");
        activityMapper.decrementParticipants(activityId);
        return Result.success("已取消报名");
    }

    public Result<?> myActivities(Long userId) {
        return Result.success(activityMapper.findByUserId(userId));
    }

    public Result<?> signedActivities(Long userId) {
        return Result.success(signupMapper.findSignupsByUserId(userId));
    }

    public Result<?> adminList() {
        return Result.success(activityMapper.findAllForAdmin());
    }

    @Transactional
    public Result<?> adminDelete(Long id) {
        signupMapper.deleteByActivityId(id);
        activityMapper.deleteById(id);
        return Result.success("删除成功");
    }

    private void autoUpdateStatus(List<CampusActivity> list) {
        if (list != null) {
            for (CampusActivity a : list) {
                autoUpdateStatus(a);
            }
        }
    }

    private void autoUpdateStatus(CampusActivity a) {
        LocalDateTime now = LocalDateTime.now();
        if (a.getEndTime() != null && a.getEndTime().isBefore(now)) {
            if (!"ended".equals(a.getStatus())) {
                a.setStatus("ended");
            }
        } else if (a.getStartTime() != null && a.getStartTime().isBefore(now)) {
            if (!"ended".equals(a.getStatus()) && !"ongoing".equals(a.getStatus())) {
                a.setStatus("ongoing");
            }
        }
    }

    private Result<?> validateActivityTimes(CampusActivity activity) {
        if (activity.getStartTime() == null) {
            return Result.error("请选择开始时间");
        }
        if (activity.getEndTime() == null) {
            return Result.error("请选择结束时间");
        }
        if (!activity.getEndTime().isAfter(activity.getStartTime())) {
            return Result.error("结束时间必须晚于开始时间");
        }
        if (activity.getSignupDeadline() != null
                && activity.getSignupDeadline().isAfter(activity.getEndTime())) {
            return Result.error("报名截止时间不能晚于活动结束时间");
        }
        return null;
    }

    private Result<?> validateSignupInfo(String realName, String className, String studentId) {
        if (realName == null || realName.trim().isEmpty()) {
            return Result.error("请填写姓名");
        }
        if (className == null || className.trim().isEmpty()) {
            return Result.error("请填写班级");
        }
        if (studentId == null || studentId.trim().isEmpty()) {
            return Result.error("请填写学号");
        }
        return null;
    }
}
