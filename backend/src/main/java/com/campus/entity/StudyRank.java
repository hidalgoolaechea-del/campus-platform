package com.campus.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class StudyRank {
    private Long id;
    private Long userId;
    private Integer weekDuration;
    private Integer monthDuration;
    private Integer totalDuration;
    private LocalDateTime rankTime;
    
    // 关联字段
    private String username;
    private String nickname;
    private String userAvatar;
    private Integer rank;
}