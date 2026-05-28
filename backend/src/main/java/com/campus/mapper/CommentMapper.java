package com.campus.mapper;

import com.campus.entity.Comment;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface CommentMapper {
    
    @Select("SELECT id, user_id AS userId, target_type AS targetType, target_id AS targetId, parent_id AS parentId, " +
            "reply_user_id AS replyUserId, content, like_count AS likeCount, status, create_time AS createTime " +
            "FROM comment WHERE id = #{id}")
    Comment findById(Long id);
    
    @Select("SELECT c.id, c.user_id AS userId, c.target_type AS targetType, c.target_id AS targetId, c.parent_id AS parentId, c.reply_user_id AS replyUserId, " +
            "c.content, c.like_count AS likeCount, c.status, c.create_time AS createTime, " +
            "u.username, u.nickname, u.avatar AS userAvatar, ru.nickname AS replyNickname " +
            "FROM comment c " +
            "LEFT JOIN sys_user u ON c.user_id = u.id " +
            "LEFT JOIN sys_user ru ON c.reply_user_id = ru.id " +
            "WHERE c.target_type = #{targetType} AND c.target_id = #{targetId} AND c.status = 1 " +
            "ORDER BY c.create_time DESC")
    List<Comment> findByTarget(@Param("targetType") String targetType, @Param("targetId") Long targetId);

    @Select("<script>" +
            "SELECT c.id, c.user_id AS userId, c.target_type AS targetType, c.target_id AS targetId, c.parent_id AS parentId, c.reply_user_id AS replyUserId, c.content, " +
            "COALESCE(lc.like_count, 0) AS likeCount, c.status, c.create_time AS createTime, " +
            "u.username, u.nickname, u.avatar AS userAvatar, ru.nickname AS replyNickname, " +
            "CASE WHEN ul.comment_id IS NULL THEN FALSE ELSE TRUE END AS liked " +
            "FROM comment c " +
            "LEFT JOIN sys_user u ON c.user_id = u.id " +
            "LEFT JOIN sys_user ru ON c.reply_user_id = ru.id " +
            "LEFT JOIN (" +
            "  SELECT comment_id, COUNT(*) AS like_count FROM comment_like GROUP BY comment_id" +
            ") lc ON lc.comment_id = c.id " +
            "LEFT JOIN comment_like ul ON ul.comment_id = c.id " +
            "  <if test='userId != null'>AND ul.user_id = #{userId}</if>" +
            "  <if test='userId == null'>AND 1 = 0</if>" +
            "WHERE c.target_type = #{targetType} AND c.target_id = #{targetId} AND c.status = 1 " +
            "<choose>" +
            "  <when test='sort == \"hot\"'>ORDER BY COALESCE(lc.like_count, 0) DESC, c.create_time DESC</when>" +
            "  <otherwise>ORDER BY c.create_time DESC</otherwise>" +
            "</choose>" +
            "</script>")
    List<Comment> findByTargetWithLikeState(@Param("targetType") String targetType,
                                            @Param("targetId") Long targetId,
                                            @Param("userId") Long userId,
                                            @Param("sort") String sort);
    
    @Select("SELECT c.id, c.user_id AS userId, c.target_type AS targetType, c.target_id AS targetId, c.parent_id AS parentId, c.reply_user_id AS replyUserId, " +
            "c.content, c.like_count AS likeCount, c.status, c.create_time AS createTime, " +
            "u.username, u.nickname, u.avatar AS userAvatar, ru.nickname AS replyNickname " +
            "FROM comment c " +
            "LEFT JOIN sys_user u ON c.user_id = u.id " +
            "LEFT JOIN sys_user ru ON c.reply_user_id = ru.id " +
            "WHERE c.user_id = #{userId} AND c.status = 1 " +
            "ORDER BY c.create_time DESC")
    List<Comment> findByUserId(Long userId);

    @Select("SELECT c.*, u.username, u.nickname, u.avatar AS user_avatar, ru.nickname AS reply_nickname " +
            "FROM comment c " +
            "LEFT JOIN sys_user u ON c.user_id = u.id " +
            "LEFT JOIN sys_user ru ON c.reply_user_id = ru.id " +
            "ORDER BY c.id DESC")
    List<Comment> findAllForAdmin();
    
    @Select("SELECT COUNT(*) FROM comment")
    Integer countAll();
    
    @Insert("INSERT INTO comment (user_id, target_type, target_id, parent_id, reply_user_id, content, like_count, status) " +
            "VALUES (#{userId}, #{targetType}, #{targetId}, #{parentId}, #{replyUserId}, #{content}, #{likeCount}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Comment comment);

    @Insert("INSERT INTO comment (user_id, target_type, target_id, parent_id, reply_user_id, content, like_count, status) " +
            "SELECT #{userId}, c.target_type, c.target_id, c.id, c.user_id, #{content}, 0, 1 " +
            "FROM comment c WHERE c.id = #{parentId}")
    int insertReplyByParent(@Param("userId") Long userId,
                            @Param("parentId") Long parentId,
                            @Param("content") String content);
    
    @Update("UPDATE comment SET content = #{content}, like_count = #{likeCount}, status = #{status} WHERE id = #{id}")
    void update(Comment comment);
    
    @Delete("DELETE FROM comment WHERE id = #{id}")
    void deleteById(Long id);
    
    @Delete("DELETE FROM comment WHERE target_type = #{targetType} AND target_id = #{targetId}")
    void deleteByTarget(@Param("targetType") String targetType, @Param("targetId") Long targetId);

    @Select("SELECT COUNT(*) FROM comment WHERE target_type = #{targetType} AND target_id = #{targetId} AND status = 1")
    int countByTarget(@Param("targetType") String targetType, @Param("targetId") Long targetId);

    @Update("UPDATE comment SET like_count = like_count + 1 WHERE id = #{id}")
    void incrementLikeCount(@Param("id") Long id);

    @Update("UPDATE comment SET like_count = CASE WHEN like_count > 0 THEN like_count - 1 ELSE 0 END WHERE id = #{id}")
    void decrementLikeCount(@Param("id") Long id);

    @Select("SELECT id FROM comment WHERE user_id = #{userId}")
    List<Long> findIdsByUserId(@Param("userId") Long userId);

    @Delete("DELETE FROM comment WHERE user_id = #{userId}")
    void deleteByUserId(@Param("userId") Long userId);

    @Select("SELECT c.id, c.user_id AS userId, c.content, c.target_id AS targetId, c.create_time AS createTime, " +
            "u.nickname, u.avatar AS userAvatar, p.title AS targetTitle " +
            "FROM comment c JOIN post p ON c.target_id = p.id " +
            "JOIN sys_user u ON c.user_id = u.id " +
            "WHERE p.user_id = #{userId} AND c.user_id != #{userId} AND c.target_type = 'post' AND c.status = 1 " +
            "ORDER BY c.create_time DESC LIMIT #{limit} OFFSET #{offset}")
    List<Map<String, Object>> findCommentsOnMyPosts(@Param("userId") Long userId, @Param("offset") int offset, @Param("limit") int limit);

    @Select("SELECT c.id, c.user_id AS userId, c.content, c.target_id AS targetId, c.create_time AS createTime, " +
            "u.nickname, u.avatar AS userAvatar, g.title AS targetTitle " +
            "FROM comment c JOIN goods g ON c.target_id = g.id " +
            "JOIN sys_user u ON c.user_id = u.id " +
            "WHERE g.user_id = #{userId} AND c.user_id != #{userId} AND c.target_type = 'goods' AND c.status = 1 " +
            "ORDER BY c.create_time DESC LIMIT #{limit} OFFSET #{offset}")
    List<Map<String, Object>> findCommentsOnMyGoods(@Param("userId") Long userId, @Param("offset") int offset, @Param("limit") int limit);

    @Select("SELECT c.id, c.user_id AS userId, c.content, c.target_id AS targetId, c.create_time AS createTime, " +
            "u.nickname, u.avatar AS userAvatar, m.title AS targetTitle " +
            "FROM comment c JOIN material m ON c.target_id = m.id " +
            "JOIN sys_user u ON c.user_id = u.id " +
            "WHERE m.user_id = #{userId} AND c.user_id != #{userId} AND c.target_type = 'material' AND c.status = 1 " +
            "ORDER BY c.create_time DESC LIMIT #{limit} OFFSET #{offset}")
    List<Map<String, Object>> findCommentsOnMyMaterials(@Param("userId") Long userId, @Param("offset") int offset, @Param("limit") int limit);

    @Select("SELECT COUNT(*) FROM comment c JOIN post p ON c.target_id = p.id " +
            "WHERE p.user_id = #{userId} AND c.user_id != #{userId} AND c.target_type = 'post' AND c.status = 1")
    Integer countCommentsOnMyPosts(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM comment c JOIN goods g ON c.target_id = g.id " +
            "WHERE g.user_id = #{userId} AND c.user_id != #{userId} AND c.target_type = 'goods' AND c.status = 1")
    Integer countCommentsOnMyGoods(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM comment c JOIN material m ON c.target_id = m.id " +
            "WHERE m.user_id = #{userId} AND c.user_id != #{userId} AND c.target_type = 'material' AND c.status = 1")
    Integer countCommentsOnMyMaterials(@Param("userId") Long userId);
}
