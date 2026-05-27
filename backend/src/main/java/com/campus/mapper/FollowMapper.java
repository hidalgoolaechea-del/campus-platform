package com.campus.mapper;

import com.campus.entity.Follow;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface FollowMapper {

    @Insert("INSERT INTO follow (follower_id, following_id, create_time) VALUES (#{followerId}, #{followingId}, NOW())")
    int insert(Follow follow);

    @Delete("DELETE FROM follow WHERE follower_id = #{followerId} AND following_id = #{followingId}")
    int delete(@Param("followerId") Long followerId, @Param("followingId") Long followingId);

    @Select("SELECT * FROM follow WHERE follower_id = #{followerId} AND following_id = #{followingId}")
    Follow findByFollowerAndFollowing(@Param("followerId") Long followerId, @Param("followingId") Long followingId);

    @Select("SELECT f.*, u.username, u.nickname, u.avatar as userAvatar FROM follow f " +
            "LEFT JOIN sys_user u ON f.following_id = u.id WHERE f.follower_id = #{userId}")
    List<Follow> findFollowingByUserId(@Param("userId") Long userId);

    @Select("SELECT f.*, u.username, u.nickname, u.avatar as userAvatar FROM follow f " +
            "LEFT JOIN sys_user u ON f.follower_id = u.id WHERE f.following_id = #{userId}")
    List<Follow> findFollowersByUserId(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM follow WHERE follower_id = #{userId}")
    int countFollowing(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM follow WHERE following_id = #{userId}")
    int countFollowers(@Param("userId") Long userId);

    @Select("SELECT following_id FROM follow WHERE follower_id = #{userId}")
    List<Long> findFollowingIds(@Param("userId") Long userId);
}