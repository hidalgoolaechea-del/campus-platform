package com.campus.mapper;

import com.campus.entity.Message;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface MessageMapper {

    @Insert("INSERT INTO message (sender_id, receiver_id, content, is_read, create_time) " +
            "VALUES (#{senderId}, #{receiverId}, #{content}, #{isRead}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Message message);

    @Select("SELECT id, sender_id AS senderId, receiver_id AS receiverId, content, is_read AS isRead, create_time AS createTime " +
            "FROM message WHERE (sender_id = #{userId1} AND receiver_id = #{userId2}) " +
            "OR (sender_id = #{userId2} AND receiver_id = #{userId1}) ORDER BY create_time ASC")
    List<Message> findChatHistory(@Param("userId1") Long userId1, @Param("userId2") Long userId2);

    /** 当前用户参与的全部私信，时间倒序，用于聚合会话与最新一条 */
    @Select("SELECT id, sender_id AS senderId, receiver_id AS receiverId, content, is_read AS isRead, create_time AS createTime " +
            "FROM message WHERE sender_id = #{userId} OR receiver_id = #{userId} ORDER BY create_time DESC")
    List<Message> findAllByUserId(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM message WHERE receiver_id = #{receiverId} AND sender_id = #{senderId} AND is_read = 0")
    int countUnreadFromUser(@Param("receiverId") Long receiverId, @Param("senderId") Long senderId);

    @Select("SELECT COUNT(*) FROM message WHERE receiver_id = #{userId} AND is_read = 0")
    Integer countUnread(Long userId);

    @Update("UPDATE message SET is_read = 1 WHERE receiver_id = #{userId} AND sender_id = #{senderId}")
    void markAsRead(@Param("userId") Long userId, @Param("senderId") Long senderId);

    @Delete("DELETE FROM message WHERE id = #{id}")
    void deleteById(Long id);

    @Select("SELECT id, sender_id AS senderId, receiver_id AS receiverId, content, is_read AS isRead, create_time AS createTime " +
            "FROM message WHERE id = #{id}")
    Message findById(@Param("id") Long id);

    @Delete("DELETE FROM message WHERE ((sender_id = #{userId} AND receiver_id = #{peerId}) OR (sender_id = #{peerId} AND receiver_id = #{userId}))")
    int deleteConversation(@Param("userId") Long userId, @Param("peerId") Long peerId);

    @Delete("DELETE FROM message WHERE sender_id = #{userId} OR receiver_id = #{userId}")
    int clearAllByUser(@Param("userId") Long userId);

    @Delete("DELETE FROM message WHERE sender_id = #{userId} OR receiver_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);
}
