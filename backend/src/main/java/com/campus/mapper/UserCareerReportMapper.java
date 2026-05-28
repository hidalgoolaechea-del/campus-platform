package com.campus.mapper;

import com.campus.entity.UserCareerReport;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserCareerReportMapper {

    @Insert("INSERT INTO user_career_report (user_id, major, interest, content, create_time) " +
            "VALUES (#{userId}, #{major}, #{interest}, #{content}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(UserCareerReport report);

    @Select("SELECT * FROM user_career_report WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<UserCareerReport> findByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM user_career_report ORDER BY create_time DESC LIMIT #{limit}")
    List<UserCareerReport> findRecent(@Param("limit") int limit);

    @Select("SELECT * FROM user_career_report WHERE id = #{id}")
    UserCareerReport findById(@Param("id") Long id);

    @Delete("DELETE FROM user_career_report WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    @Delete("DELETE FROM user_career_report WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);
}
