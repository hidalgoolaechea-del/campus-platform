package com.campus.mapper;

import com.campus.entity.StudyRecord;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface StudyRecordMapper {

    @Select("SELECT id, user_id AS userId, study_type AS studyType, duration, start_time AS startTime, end_time AS endTime, create_time AS createTime " +
            "FROM study_record WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<StudyRecord> selectByUserId(Long userId);

    @Insert("INSERT INTO study_record (user_id, study_type, duration, start_time, end_time, create_time) VALUES (#{userId}, #{studyType}, #{duration}, #{startTime}, #{endTime}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(StudyRecord record);

    @Select("SELECT id, user_id AS userId, study_type AS studyType, duration, start_time AS startTime, end_time AS endTime, create_time AS createTime " +
            "FROM study_record WHERE id = #{id} AND user_id = #{userId} LIMIT 1")
    StudyRecord selectByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Update("UPDATE study_record SET study_type = #{studyType}, duration = #{duration}, end_time = #{endTime}, create_time = #{createTime} " +
            "WHERE id = #{id} AND user_id = #{userId}")
    int finalizePomodoroRecord(StudyRecord record);

    @Delete("DELETE FROM study_record WHERE user_id = #{userId}")
    int deleteByUserId(Long userId);

    @Delete("DELETE FROM study_record")
    int deleteAll();

    @Select("SELECT COALESCE(SUM(duration), 0) FROM study_record WHERE user_id = #{userId} AND study_type <> '学习打卡'")
    Integer selectTotalDurationByUserId(Long userId);

    @Select("SELECT COALESCE(SUM(duration), 0) FROM study_record WHERE user_id = #{userId} AND study_type <> '学习打卡' AND create_time >= #{start} AND create_time < #{end}")
    Integer selectDurationByUserAndRange(@Param("userId") Long userId, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Select("SELECT id, user_id AS userId, study_type AS studyType, duration, start_time AS startTime, end_time AS endTime, create_time AS createTime " +
            "FROM study_record WHERE user_id = #{userId} AND create_time >= #{start} AND create_time < #{end} ORDER BY create_time ASC")
    List<StudyRecord> selectByUserIdAndTimeRange(@Param("userId") Long userId, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Select("SELECT study_type AS type, COALESCE(SUM(duration), 0) AS duration " +
            "FROM study_record WHERE user_id = #{userId} AND study_type <> '学习打卡' GROUP BY study_type ORDER BY duration DESC")
    List<Map<String, Object>> selectTypeStatsByUser(@Param("userId") Long userId);

    @Select("SELECT study_type AS studyType, COALESCE(SUM(duration), 0) AS duration " +
            "FROM study_record WHERE user_id = #{userId} AND study_type <> '学习打卡' GROUP BY study_type ORDER BY duration DESC")
    List<StudyRecord> selectTypeDurationRowsByUser(@Param("userId") Long userId);

    @Select("<script>" +
            "SELECT u.id AS userId, COALESCE(SUM(sr.duration), 0) AS duration, " +
            "u.username AS username, u.nickname AS nickname, u.avatar AS userAvatar " +
            "FROM sys_user u " +
            "LEFT JOIN study_record sr ON sr.user_id = u.id AND sr.study_type &lt;&gt; '学习打卡' " +
            "<if test='start != null'>AND sr.create_time &gt;= #{start} AND sr.create_time &lt; #{end}</if> " +
            "GROUP BY u.id, u.username, u.nickname, u.avatar " +
            "ORDER BY duration DESC " +
            "LIMIT #{limit}" +
            "</script>")
    List<StudyRecord> selectRankList(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end, @Param("limit") Integer limit);

    @Select("SELECT u.id AS userId, COALESCE(SUM(sr.duration), 0) AS duration, " +
            "u.username AS username, u.nickname AS nickname, u.avatar AS userAvatar " +
            "FROM sys_user u " +
            "LEFT JOIN study_record sr ON sr.user_id = u.id AND sr.study_type <> '学习打卡' " +
            "GROUP BY u.id, u.username, u.nickname, u.avatar " +
            "ORDER BY duration DESC " +
            "LIMIT #{limit}")
    List<StudyRecord> selectTotalRankList(@Param("limit") Integer limit);

    @Select("SELECT id, user_id AS userId, study_type AS studyType, duration, start_time AS startTime, end_time AS endTime, create_time AS createTime " +
            "FROM study_record ORDER BY create_time DESC")
    List<StudyRecord> selectAll();

    default void createTableIfNotExists() {
    }
}
