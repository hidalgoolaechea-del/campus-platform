package com.campus.mapper;

import com.campus.entity.Post;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

@Mapper
public interface PostMapper {

    @Select("SELECT p.id AS id, p.user_id AS userId, p.category_id AS categoryId, p.title AS title, p.content AS content, " +
            "p.images AS images, p.view_count AS viewCount, p.like_count AS likeCount, p.comment_count AS commentCount, " +
            "p.collect_count AS collectCount, p.status AS status, p.is_top AS isTop, p.create_time AS createTime, p.update_time AS updateTime, " +
            "c.name AS categoryName, u.username AS username, u.nickname AS nickname, u.avatar AS userAvatar " +
            "FROM post p " +
            "LEFT JOIN category c ON p.category_id = c.id " +
            "LEFT JOIN sys_user u ON p.user_id = u.id " +
            "WHERE p.id = #{id}")
    Post findById(@Param("id") Long id);

    @Select("SELECT p.id AS id, p.user_id AS userId, p.category_id AS categoryId, p.title AS title, p.content AS content, " +
            "p.images AS images, p.view_count AS viewCount, p.like_count AS likeCount, p.comment_count AS commentCount, " +
            "p.collect_count AS collectCount, p.status AS status, p.is_top AS isTop, p.create_time AS createTime, p.update_time AS updateTime, " +
            "c.name AS categoryName, u.username AS username, u.nickname AS nickname, u.avatar AS userAvatar " +
            "FROM post p " +
            "LEFT JOIN category c ON p.category_id = c.id " +
            "LEFT JOIN sys_user u ON p.user_id = u.id " +
            "WHERE p.category_id = #{categoryId} AND p.status = 1 " +
            "ORDER BY p.id DESC")
    List<Post> findByCategoryId(@Param("categoryId") Long categoryId);

    @Select("SELECT p.id AS id, p.user_id AS userId, p.category_id AS categoryId, p.title AS title, p.content AS content, " +
            "p.images AS images, p.view_count AS viewCount, p.like_count AS likeCount, p.comment_count AS commentCount, " +
            "p.collect_count AS collectCount, p.status AS status, p.is_top AS isTop, p.create_time AS createTime, p.update_time AS updateTime, " +
            "c.name AS categoryName, u.username AS username, u.nickname AS nickname, u.avatar AS userAvatar " +
            "FROM post p " +
            "LEFT JOIN category c ON p.category_id = c.id " +
            "LEFT JOIN sys_user u ON p.user_id = u.id " +
            "ORDER BY p.id DESC")
    List<Post> findAll();

    @Select("<script>" +
            "SELECT p.id AS id, p.user_id AS userId, p.category_id AS categoryId, p.title AS title, p.content AS content, " +
            "p.images AS images, p.view_count AS viewCount, p.like_count AS likeCount, p.comment_count AS commentCount, " +
            "p.collect_count AS collectCount, p.status AS status, p.is_top AS isTop, p.create_time AS createTime, p.update_time AS updateTime, " +
            "c.name AS categoryName, u.username AS username, u.nickname AS nickname, u.avatar AS userAvatar " +
            "FROM post p " +
            "LEFT JOIN category c ON p.category_id = c.id " +
            "LEFT JOIN sys_user u ON p.user_id = u.id " +
            "WHERE p.status = 1 " +
            "<if test='categoryId != null'>AND p.category_id = #{categoryId} </if>" +
            "<if test='keyword != null and keyword != \"\"'>AND (p.title LIKE CONCAT('%', #{keyword}, '%') OR p.content LIKE CONCAT('%', #{keyword}, '%')) </if>" +
            "ORDER BY p.id DESC " +
            "LIMIT #{limit} OFFSET #{offset}" +
            "</script>")
    List<Post> findList(@Param("categoryId") Long categoryId,
                        @Param("keyword") String keyword,
                        @Param("offset") Integer offset,
                        @Param("limit") Integer limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM post p " +
            "WHERE p.status = 1 " +
            "<if test='categoryId != null'>AND p.category_id = #{categoryId} </if>" +
            "<if test='keyword != null and keyword != \"\"'>AND (p.title LIKE CONCAT('%', #{keyword}, '%') OR p.content LIKE CONCAT('%', #{keyword}, '%')) </if>" +
            "</script>")
    int countList(@Param("categoryId") Long categoryId, @Param("keyword") String keyword);

    @Select("SELECT p.id AS id, p.user_id AS userId, p.category_id AS categoryId, p.title AS title, p.content AS content, " +
            "p.images AS images, p.view_count AS viewCount, p.like_count AS likeCount, p.comment_count AS commentCount, " +
            "p.collect_count AS collectCount, p.status AS status, p.is_top AS isTop, p.create_time AS createTime, p.update_time AS updateTime, " +
            "c.name AS categoryName, u.username AS username, u.nickname AS nickname, u.avatar AS userAvatar " +
            "FROM post p " +
            "LEFT JOIN category c ON p.category_id = c.id " +
            "LEFT JOIN sys_user u ON p.user_id = u.id " +
            "WHERE p.status = 1 " +
            "ORDER BY p.view_count DESC, p.id DESC " +
            "LIMIT #{limit}")
    List<Post> findHot(@Param("limit") Integer limit);

    @Select("SELECT p.id AS id, p.user_id AS userId, p.category_id AS categoryId, p.title AS title, p.content AS content, " +
            "p.images AS images, p.view_count AS viewCount, p.like_count AS likeCount, p.comment_count AS commentCount, " +
            "p.collect_count AS collectCount, p.status AS status, p.is_top AS isTop, p.create_time AS createTime, p.update_time AS updateTime, " +
            "c.name AS categoryName, u.username AS username, u.nickname AS nickname, u.avatar AS userAvatar " +
            "FROM post p " +
            "LEFT JOIN category c ON p.category_id = c.id " +
            "LEFT JOIN sys_user u ON p.user_id = u.id " +
            "WHERE p.user_id = #{userId} " +
            "ORDER BY p.id DESC")
    List<Post> findByUserId(@Param("userId") Long userId);

    @Insert("INSERT INTO post (user_id, category_id, title, content, images, view_count, like_count, comment_count, collect_count, status, is_top) " +
            "VALUES (#{userId}, #{categoryId}, #{title}, #{content}, #{images}, #{viewCount}, #{likeCount}, #{commentCount}, #{collectCount}, #{status}, #{isTop})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Post post);

    @Update("UPDATE post SET category_id = #{categoryId}, title = #{title}, content = #{content}, images = #{images}, update_time = CURRENT_TIMESTAMP WHERE id = #{id}")
    int update(Post post);

    @Delete("DELETE FROM post WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    @Update("UPDATE post SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Update("UPDATE post SET view_count = view_count + 1 WHERE id = #{id}")
    int incrementViewCount(@Param("id") Long id);

    @Update("UPDATE post SET like_count = like_count + 1 WHERE id = #{id}")
    int incrementLikeCount(@Param("id") Long id);

    @Update("UPDATE post SET like_count = CASE WHEN like_count > 0 THEN like_count - 1 ELSE 0 END WHERE id = #{id}")
    int decrementLikeCount(@Param("id") Long id);

    @Update("UPDATE post SET comment_count = comment_count + 1 WHERE id = #{id}")
    int incrementCommentCount(@Param("id") Long id);

    @Update("UPDATE post SET comment_count = GREATEST(0, comment_count - #{n}) WHERE id = #{id}")
    int decrementCommentCountBy(@Param("id") Long id, @Param("n") int n);

    @Update("UPDATE post SET collect_count = collect_count + 1 WHERE id = #{id}")
    int incrementCollectCount(@Param("id") Long id);

    @Update("UPDATE post SET collect_count = CASE WHEN collect_count > 0 THEN collect_count - 1 ELSE 0 END WHERE id = #{id}")
    int decrementCollectCount(@Param("id") Long id);

    @Update("UPDATE post SET like_count = #{count} WHERE id = #{id}")
    int updateLikeCount(@Param("id") Long id, @Param("count") Integer count);

    @Update("UPDATE post SET collect_count = #{count} WHERE id = #{id}")
    int updateCollectCount(@Param("id") Long id, @Param("count") Integer count);

    @Select("SELECT COUNT(*) FROM post")
    Long countAll();

    @Select("SELECT COUNT(*) FROM post WHERE status = #{status}")
    Long countByStatus(@Param("status") Integer status);

    @Update("UPDATE post SET images = #{images}, update_time = CURRENT_TIMESTAMP WHERE id = #{id}")
    int updateImages(@Param("id") Long id, @Param("images") String images);

    @Delete("DELETE FROM post WHERE id = #{id}")
    void delete(Long id);

    @Select("SELECT id FROM post WHERE user_id = #{userId}")
    List<Long> findIdsByUserId(@Param("userId") Long userId);

    @Delete("DELETE FROM post WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);

    @Select("SELECT pl.user_id AS userId, pl.post_id AS targetId, pl.create_time AS createTime, " +
            "u.nickname, u.avatar AS userAvatar, p.title AS targetTitle " +
            "FROM post_like pl JOIN post p ON pl.post_id = p.id " +
            "JOIN sys_user u ON pl.user_id = u.id " +
            "WHERE p.user_id = #{userId} AND pl.user_id != #{userId} " +
            "ORDER BY pl.create_time DESC LIMIT #{limit} OFFSET #{offset}")
    List<Map<String, Object>> findLikesOnMyPosts(@Param("userId") Long userId, @Param("offset") int offset, @Param("limit") int limit);

    @Select("SELECT COUNT(*) FROM post_like pl JOIN post p ON pl.post_id = p.id " +
            "WHERE p.user_id = #{userId} AND pl.user_id != #{userId}")
    Integer countLikesOnMyPosts(@Param("userId") Long userId);
}