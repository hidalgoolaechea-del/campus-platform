package com.campus.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CampusActivity {
    private Long id;
    private Long userId;
    private String title;
    private String description;
    private String coverImage;
    private String location;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime signupDeadline;
    private Integer maxParticipants;
    private Integer currentParticipants;
    private String type;
    private String category;
    private String contact;
    private String status;
    private Integer viewCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // JOIN fields
    private String username;
    private String nickname;
    private String userAvatar;
}
