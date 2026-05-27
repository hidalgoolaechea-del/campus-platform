package com.campus.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class StudyRecord {
    private Long id;
    private Long userId;
    private String studyType;
    private Integer duration;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime createTime;
    
    private String username;
    private String nickname;
    private String userAvatar;
}
