package com.campus.mapper;

import com.campus.entity.StudyTask;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface StudyTaskMapper {

    @Update("CREATE TABLE IF NOT EXISTS study_task (" +
            "id BIGINT PRIMARY KEY AUTO_INCREMENT, " +
            "user_id BIGINT NOT NULL, " +
            "name VARCHAR(100) NOT NULL, " +
            "type VARCHAR(50) DEFAULT '其他学习', " +
            "planned_duration INT DEFAULT 25, " +
            "completed INT DEFAULT 0, " +
            "completed_duration INT DEFAULT 0, " +
            "create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP)")
    void createTableIfNotExists();

    @Select("SELECT id, user_id AS userId, name, type, planned_duration AS plannedDuration, " +
            "completed, completed_duration AS completedDuration, create_time AS createTime, update_time AS updateTime " +
            "FROM study_task WHERE user_id = #{userId} ORDER BY completed ASC, id DESC")
    List<StudyTask> selectByUserId(@Param("userId") Long userId);

    @Insert("INSERT INTO study_task (user_id, name, type, planned_duration, completed, completed_duration, create_time, update_time) " +
            "VALUES (#{userId}, #{name}, #{type}, #{plannedDuration}, #{completed}, #{completedDuration}, #{createTime}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(StudyTask task);

    @Update("UPDATE study_task SET completed = #{completed}, completed_duration = #{completedDuration}, update_time = CURRENT_TIMESTAMP " +
            "WHERE id = #{id} AND user_id = #{userId}")
    int updateStatus(StudyTask task);

    @Delete("DELETE FROM study_task WHERE id = #{id} AND user_id = #{userId}")
    int deleteByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Delete("DELETE FROM study_task WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);
}
