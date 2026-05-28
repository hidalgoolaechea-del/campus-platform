package com.campus.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface CommentLikeMapper {
    @Update("CREATE TABLE IF NOT EXISTS comment_like (" +
            "id BIGINT PRIMARY KEY AUTO_INCREMENT, " +
            "comment_id BIGINT NOT NULL, " +
            "user_id BIGINT NOT NULL, " +
            "create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP)")
    void ensureTable();

    @Update("CREATE UNIQUE INDEX IF NOT EXISTS uk_comment_user ON comment_like(comment_id, user_id)")
    void ensureUniqueIndex();

    @Select("SELECT COUNT(*) FROM comment_like WHERE user_id = #{userId} AND comment_id = #{commentId}")
    int exists(@Param("userId") Long userId, @Param("commentId") Long commentId);

    @Insert("INSERT INTO comment_like (user_id, comment_id) VALUES (#{userId}, #{commentId})")
    void insert(@Param("userId") Long userId, @Param("commentId") Long commentId);

    @Delete("DELETE FROM comment_like WHERE user_id = #{userId} AND comment_id = #{commentId}")
    void delete(@Param("userId") Long userId, @Param("commentId") Long commentId);

    @Delete("DELETE FROM comment_like WHERE comment_id = #{commentId}")
    void deleteByCommentId(@Param("commentId") Long commentId);

    @Select("SELECT COUNT(DISTINCT user_id) FROM comment_like WHERE comment_id = #{commentId}")
    int countByCommentId(@Param("commentId") Long commentId);

    @Delete("DELETE FROM comment_like WHERE user_id = #{userId}")
    void deleteByUserId(@Param("userId") Long userId);
}
