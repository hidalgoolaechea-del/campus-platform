package com.campus.mapper;

import com.campus.entity.PostCollect;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface PostCollectMapper {
    @Update("CREATE TABLE IF NOT EXISTS post_collect (" +
            "id BIGINT PRIMARY KEY AUTO_INCREMENT, " +
            "user_id BIGINT NOT NULL, " +
            "post_id BIGINT NOT NULL, " +
            "type VARCHAR(20) DEFAULT 'post', " +
            "create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP)")
    void ensureTable();

    @Update("ALTER TABLE post_collect ADD COLUMN IF NOT EXISTS type VARCHAR(20) DEFAULT 'post'")
    void ensureTypeColumn();

    @Update("UPDATE post_collect SET type = 'post' WHERE type IS NULL OR type = ''")
    void backfillType();

    @Update("CREATE UNIQUE INDEX IF NOT EXISTS uk_user_post_collect_type ON post_collect(user_id, post_id, type)")
    void ensureUniqueIndex();

    @Select("SELECT id, user_id AS userId, post_id AS postId, type, create_time AS createTime " +
            "FROM post_collect WHERE user_id = #{userId} AND post_id = #{postId} AND (type = #{type} OR type IS NULL OR type = '')")
    PostCollect findByUserAndPost(@Param("userId") Long userId, @Param("postId") Long postId, @Param("type") String type);

    @Insert("INSERT INTO post_collect (user_id, post_id, type) VALUES (#{userId}, #{postId}, #{type})")
    void insert(@Param("userId") Long userId, @Param("postId") Long postId, @Param("type") String type);

    @Select("SELECT id, user_id AS userId, post_id AS postId, type, create_time AS createTime " +
            "FROM post_collect WHERE user_id = #{userId} AND (type = #{type} OR type IS NULL OR type = '') ORDER BY id DESC")
    List<PostCollect> findByUserId(@Param("userId") Long userId, @Param("type") String type);

    @Delete("DELETE FROM post_collect WHERE user_id = #{userId} AND post_id = #{postId} AND (type = #{type} OR type IS NULL OR type = '')")
    void delete(@Param("userId") Long userId, @Param("postId") Long postId, @Param("type") String type);

    @Delete("DELETE FROM post_collect WHERE post_id = #{postId}")
    void deleteByPostId(@Param("postId") Long postId);

    @Select("SELECT COUNT(DISTINCT user_id) FROM post_collect WHERE post_id = #{postId} AND (type = #{type} OR type IS NULL OR type = '')")
    int countByPostId(@Param("postId") Long postId, @Param("type") String type);
}
