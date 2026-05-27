package com.campus.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Comment {
    private Long id;
    private Long userId;
    private String targetType;
    private Long targetId;
    private Long parentId;
    private Long replyUserId;
    private String content;
    private Integer likeCount;
    private Integer status;
    private LocalDateTime createTime;
    
    private String username;
    private String userAvatar;
    private String nickname;
    private String replyNickname;
    private Boolean liked;
}
