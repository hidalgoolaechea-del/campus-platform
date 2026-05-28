package com.campus.mapper;

import com.campus.entity.ActivitySignup;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface ActivitySignupMapper {

    @Select("SELECT id, activity_id AS activityId, user_id AS userId, real_name AS realName, class_name AS className, " +
            "student_id AS studentId, status, create_time AS createTime FROM activity_signup WHERE id = #{id}")
    ActivitySignup findById(Long id);

    @Select("SELECT id, activity_id AS activityId, user_id AS userId, real_name AS realName, class_name AS className, " +
            "student_id AS studentId, status, create_time AS createTime FROM activity_signup " +
            "WHERE activity_id = #{activityId} AND user_id = #{userId} AND status = 'joined'")
    ActivitySignup findByActivityIdAndUserId(@Param("activityId") Long activityId, @Param("userId") Long userId);

    @Insert("INSERT INTO activity_signup (activity_id, user_id, real_name, class_name, student_id, status) " +
            "VALUES (#{activityId}, #{userId}, #{realName}, #{className}, #{studentId}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ActivitySignup signup);

    @Update("UPDATE activity_signup SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    @Select("SELECT COUNT(*) FROM activity_signup WHERE activity_id = #{activityId} AND status = 'joined'")
    int countByActivityId(Long activityId);

    @Delete("DELETE FROM activity_signup WHERE activity_id = #{activityId}")
    void deleteByActivityId(Long activityId);

    @Delete("DELETE FROM activity_signup WHERE id = #{id}")
    int deleteById(Long id);

    @Select("SELECT a.id as activity_id, a.title, a.start_time, a.end_time, a.location, a.status, a.type, a.cover_image " +
            "FROM activity_signup s INNER JOIN campus_activity a ON s.activity_id = a.id " +
            "WHERE s.user_id = #{userId} AND s.status = 'joined' ORDER BY s.id DESC")
    List<ActivitySignup> findSignupsByUserId(@Param("userId") Long userId);

    @Select("SELECT s.id, s.activity_id AS activityId, s.user_id AS userId, s.real_name AS realName, " +
            "s.class_name AS className, s.student_id AS studentId, s.status, s.create_time AS createTime, " +
            "a.title AS activityTitle, u.nickname, u.username FROM activity_signup s " +
            "LEFT JOIN campus_activity a ON s.activity_id = a.id " +
            "LEFT JOIN sys_user u ON s.user_id = u.id " +
            "WHERE s.status = 'joined' ORDER BY s.id DESC")
    List<ActivitySignup> findAllForAdmin();

    @Select("SELECT COUNT(*) FROM activity_signup WHERE status = 'joined'")
    int countAllJoined();

    @Select("SELECT FORMATDATETIME(create_time, 'yyyy-MM-dd') AS date, COUNT(*) AS count " +
            "FROM activity_signup WHERE status = 'joined' AND create_time >= DATEADD('DAY', -6, CURRENT_TIMESTAMP) " +
            "GROUP BY FORMATDATETIME(create_time, 'yyyy-MM-dd') ORDER BY date")
    List<Map<String, Object>> countSignupsByDayLast7Days();
}
