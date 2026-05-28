package com.campus.mapper;

import com.campus.entity.CampusActivity;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface CampusActivityMapper {

    List<CampusActivity> findList(@Param("type") String type, @Param("category") String category,
                                  @Param("status") String status, @Param("keyword") String keyword,
                                  @Param("offset") int offset, @Param("limit") int limit);

    int countList(@Param("type") String type, @Param("category") String category,
                  @Param("status") String status, @Param("keyword") String keyword);

    CampusActivity findById(@Param("id") Long id);

    @Select("SELECT a.id, a.user_id AS userId, a.title, a.description, a.cover_image AS coverImage, a.location, " +
            "a.start_time AS startTime, a.end_time AS endTime, a.signup_deadline AS signupDeadline, " +
            "a.max_participants AS maxParticipants, a.current_participants AS currentParticipants, " +
            "a.type, a.category, a.contact, a.status, a.view_count AS viewCount, " +
            "a.create_time AS createTime, a.update_time AS updateTime, " +
            "u.username, u.nickname, u.avatar AS userAvatar FROM campus_activity a " +
            "LEFT JOIN sys_user u ON a.user_id = u.id WHERE a.user_id = #{userId} ORDER BY a.id DESC")
    List<CampusActivity> findByUserId(@Param("userId") Long userId);

    @Insert("INSERT INTO campus_activity (user_id, title, description, cover_image, location, start_time, end_time, " +
            "signup_deadline, max_participants, current_participants, type, category, contact, status, view_count) " +
            "VALUES (#{userId}, #{title}, #{description}, #{coverImage}, #{location}, #{startTime}, #{endTime}, " +
            "#{signupDeadline}, #{maxParticipants}, #{currentParticipants}, #{type}, #{category}, #{contact}, #{status}, #{viewCount})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(CampusActivity activity);

    @Update("UPDATE campus_activity SET title = #{title}, description = #{description}, cover_image = #{coverImage}, " +
            "location = #{location}, start_time = #{startTime}, end_time = #{endTime}, " +
            "signup_deadline = #{signupDeadline}, max_participants = #{maxParticipants}, type = #{type}, " +
            "category = #{category}, contact = #{contact}, status = #{status}, update_time = CURRENT_TIMESTAMP WHERE id = #{id}")
    int update(CampusActivity activity);

    @Delete("DELETE FROM campus_activity WHERE id = #{id}")
    int deleteById(Long id);

    @Update("UPDATE campus_activity SET view_count = view_count + 1 WHERE id = #{id}")
    void incrementViewCount(Long id);

    @Update("UPDATE campus_activity SET current_participants = current_participants + 1 WHERE id = #{id}")
    void incrementParticipants(Long id);

    @Update("UPDATE campus_activity SET current_participants = current_participants - 1 WHERE id = #{id}")
    void decrementParticipants(Long id);

    @Update("UPDATE campus_activity SET status = #{status} WHERE id = #{id}")
    void updateStatus(@Param("id") Long id, @Param("status") String status);

    @Select("SELECT COUNT(*) FROM campus_activity")
    int countAll();

    @Select("SELECT a.id, a.user_id AS userId, a.title, a.description, a.cover_image AS coverImage, a.location, " +
            "a.start_time AS startTime, a.end_time AS endTime, a.signup_deadline AS signupDeadline, " +
            "a.max_participants AS maxParticipants, a.current_participants AS currentParticipants, " +
            "a.type, a.category, a.contact, a.status, a.view_count AS viewCount, " +
            "a.create_time AS createTime, a.update_time AS updateTime, " +
            "u.username, u.nickname, u.avatar AS userAvatar FROM campus_activity a " +
            "LEFT JOIN sys_user u ON a.user_id = u.id ORDER BY a.id DESC")
    List<CampusActivity> findAllForAdmin();

    @Select("SELECT status AS name, COUNT(*) AS value FROM campus_activity GROUP BY status")
    List<Map<String, Object>> groupByStatus();

    @Select("SELECT category AS name, COUNT(*) AS value FROM campus_activity GROUP BY category")
    List<Map<String, Object>> groupByCategory();

    @Select("SELECT type AS name, COUNT(*) AS value FROM campus_activity GROUP BY type")
    List<Map<String, Object>> groupByType();

    @Select("SELECT COUNT(*) FROM campus_activity WHERE status = #{status}")
    int countByStatus(@Param("status") String status);

    @Select("SELECT COALESCE(SUM(view_count), 0) FROM campus_activity")
    int sumViewCount();

    @Select("SELECT COALESCE(SUM(current_participants), 0) FROM campus_activity")
    int sumParticipants();

    @Select("SELECT id, title, current_participants AS currentParticipants, view_count AS viewCount " +
            "FROM campus_activity ORDER BY current_participants DESC, view_count DESC LIMIT #{limit}")
    List<Map<String, Object>> findTopByParticipants(@Param("limit") int limit);

    @Select("SELECT FORMATDATETIME(create_time, 'yyyy-MM-dd') AS date, COUNT(*) AS count " +
            "FROM campus_activity WHERE create_time >= DATEADD('DAY', -6, CURRENT_TIMESTAMP) " +
            "GROUP BY FORMATDATETIME(create_time, 'yyyy-MM-dd') ORDER BY date")
    List<Map<String, Object>> countCreatedByDayLast7Days();
}
