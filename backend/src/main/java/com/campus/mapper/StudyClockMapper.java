package com.campus.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface StudyClockMapper {
    
    @Select("SELECT * FROM study_clock WHERE user_id = #{userId} AND DATE(clock_time) = DATE(#{date})")
    Object findByUserAndDate(@Param("userId") Long userId, @Param("date") String date);
    
    @Select("SELECT * FROM study_clock WHERE user_id = #{userId} ORDER BY clock_time DESC")
    List<Object> findByUserId(Long userId);
    
    @Select("SELECT SUM(duration) FROM study_clock WHERE user_id = #{userId} AND DATE(clock_time) = DATE(#{date})")
    Integer sumDurationByDate(@Param("userId") Long userId, @Param("date") String date);
    
    @Insert("INSERT INTO study_clock (user_id, duration, clock_time) VALUES (#{userId}, #{duration}, #{clockTime})")
    void insert(Object clock);
    
    @Delete("DELETE FROM study_clock WHERE user_id = #{userId} AND DATE(clock_time) = DATE(#{date})")
    void deleteByUserAndDate(@Param("userId") Long userId, @Param("date") String date);

    @Delete("DELETE FROM study_clock WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);
}
