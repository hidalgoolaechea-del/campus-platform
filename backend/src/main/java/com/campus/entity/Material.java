package com.campus.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Material {
    private Long id;
    private Long userId;
    private Long categoryId;
    private String title;
    private String description;
    private String filename;
    private String fileUrl;
    private String fileType;
    private Long fileSize;
    private String coverImage;
    private Integer viewCount;
    private Integer downloadCount;
    private Integer likeCount;
    private Integer commentCount;
    private Integer collectCount;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    // 关联字段
    private String username;
    private String nickname;
    private String userAvatar;
}