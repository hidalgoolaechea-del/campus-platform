package com.campus.service;

import com.campus.entity.ScheduleCourse;
import com.campus.mapper.ScheduleCourseMapper;
import com.campus.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ScheduleService {

    @Autowired
    private ScheduleCourseMapper scheduleCourseMapper;

    public Result<?> listByUser(Long userId, Integer week) {
        List<ScheduleCourse> courses = scheduleCourseMapper.findByUserId(userId);
        if (week != null && week >= 1 && week <= 20) {
            final int w = week;
            final boolean isOdd = w % 2 == 1;
            courses = courses.stream()
                    .filter(c -> {
                        // Filter by week range
                        if (c.getStartWeek() > w || c.getEndWeek() < w) return false;
                        // Filter by week parity
                        String pattern = c.getWeekPattern() != null ? c.getWeekPattern() : "all";
                        if ("odd".equals(pattern) && !isOdd) return false;
                        if ("even".equals(pattern) && isOdd) return false;
                        return true;
                    })
                    .collect(Collectors.toList());
        }
        return Result.success(courses);
    }

    public Result<?> detail(Long id, Long userId) {
        ScheduleCourse course = scheduleCourseMapper.findById(id);
        if (course == null) {
            return Result.error("课程不存在");
        }
        if (!course.getUserId().equals(userId)) {
            return Result.error("无权查看");
        }
        return Result.success(course);
    }

    @Transactional
    public Result<?> create(ScheduleCourse course, Long userId) {
        course.setUserId(userId);
        if (course.getDayOfWeek() == null || course.getDayOfWeek() < 1 || course.getDayOfWeek() > 7) {
            return Result.error("星期格式错误");
        }
        if (course.getStartTime() == null || course.getEndTime() == null) {
            return Result.error("时间不能为空");
        }
        if (course.getWeekPattern() == null || course.getWeekPattern().isEmpty()) {
            course.setWeekPattern("all");
        }
        scheduleCourseMapper.insert(course);
        return Result.success("添加成功", course);
    }

    @Transactional
    public Result<?> update(ScheduleCourse course, Long userId) {
        ScheduleCourse exist = scheduleCourseMapper.findById(course.getId());
        if (exist == null) {
            return Result.error("课程不存在");
        }
        if (!exist.getUserId().equals(userId)) {
            return Result.error("无权修改");
        }
        scheduleCourseMapper.update(course);
        return Result.success("更新成功");
    }

    @Transactional
    public Result<?> delete(Long id, Long userId) {
        ScheduleCourse course = scheduleCourseMapper.findById(id);
        if (course == null) {
            return Result.error("课程不存在");
        }
        if (!course.getUserId().equals(userId)) {
            return Result.error("无权删除");
        }
        scheduleCourseMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
