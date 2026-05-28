package com.campus.mapper;

import com.campus.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserMapper {

    @Results(id = "userResult", value = {
        @Result(property = "isMuted", column = "is_muted"),
        @Result(property = "isDeleted", column = "is_deleted")
    })
    @Select("SELECT * FROM sys_user WHERE id = #{id}")
    User findById(Long id);

    @ResultMap("userResult")
    @Select("SELECT * FROM sys_user WHERE username = #{username}")
    User findByUsername(String username);

    @ResultMap("userResult")
    @Select("SELECT * FROM sys_user WHERE phone = #{phone}")
    User findByPhone(String phone);

    @ResultMap("userResult")
    @Select("SELECT * FROM sys_user ORDER BY id DESC")
    List<User> findAll();

    @Insert("INSERT INTO sys_user (username, password, nickname, avatar, email, phone, role, status, is_muted, create_time) " +
            "VALUES (#{username}, #{password}, #{nickname}, #{avatar}, #{email}, #{phone}, #{role}, #{status}, #{isMuted}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Update("UPDATE sys_user SET nickname = #{nickname}, avatar = #{avatar}, email = #{email}, phone = #{phone}, role = #{role}, status = #{status}, is_muted = #{isMuted} WHERE id = #{id}")
    int update(User user);

    @Update("UPDATE sys_user SET username = #{username} WHERE id = #{id}")
    int updateUsernameById(@Param("id") Long id, @Param("username") String username);

    @Delete("DELETE FROM sys_user WHERE id = #{id}")
    int deleteById(Long id);

    @Update("UPDATE sys_user SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Update("UPDATE sys_user SET is_muted = #{isMuted} WHERE id = #{id}")
    int updateMuted(@Param("id") Long id, @Param("isMuted") Integer isMuted);

    @Update("UPDATE sys_user SET password = #{password} WHERE id = #{id}")
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    @Select("SELECT COUNT(*) FROM sys_user")
    Long countAll();
}
