package com.campus.mapper;

import com.campus.entity.ScheduleCourse;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ScheduleCourseMapper {

    @Select("SELECT id, user_id AS userId, course_name AS courseName, teacher, classroom, " +
            "day_of_week AS dayOfWeek, start_time AS startTime, end_time AS endTime, " +
            "start_week AS startWeek, end_week AS endWeek, week_pattern AS weekPattern, " +
            "color, remarks, create_time AS createTime, update_time AS updateTime " +
            "FROM schedule_course WHERE user_id = #{userId} ORDER BY day_of_week, start_time")
    List<ScheduleCourse> findByUserId(Long userId);

    @Select("SELECT id, user_id AS userId, course_name AS courseName, teacher, classroom, " +
            "day_of_week AS dayOfWeek, start_time AS startTime, end_time AS endTime, " +
            "start_week AS startWeek, end_week AS endWeek, week_pattern AS weekPattern, " +
            "color, remarks, create_time AS createTime, update_time AS updateTime " +
            "FROM schedule_course WHERE id = #{id}")
    ScheduleCourse findById(Long id);

    @Insert("INSERT INTO schedule_course (user_id, course_name, teacher, classroom, day_of_week, " +
            "start_time, end_time, start_week, end_week, week_pattern, color, remarks) " +
            "VALUES (#{userId}, #{courseName}, #{teacher}, #{classroom}, #{dayOfWeek}, " +
            "#{startTime}, #{endTime}, #{startWeek}, #{endWeek}, #{weekPattern}, #{color}, #{remarks})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ScheduleCourse course);

    @Update("UPDATE schedule_course SET course_name = #{courseName}, teacher = #{teacher}, classroom = #{classroom}, " +
            "day_of_week = #{dayOfWeek}, start_time = #{startTime}, end_time = #{endTime}, " +
            "start_week = #{startWeek}, end_week = #{endWeek}, week_pattern = #{weekPattern}, " +
            "color = #{color}, remarks = #{remarks}, update_time = CURRENT_TIMESTAMP WHERE id = #{id}")
    int update(ScheduleCourse course);

    @Delete("DELETE FROM schedule_course WHERE id = #{id}")
    int deleteById(Long id);
}
