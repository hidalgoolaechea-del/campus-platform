package com.campus.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ActivitySignup {
    private Long id;
    private Long activityId;
    private Long userId;
    private String realName;
    private String className;
    private String studentId;
    private String status;
    private LocalDateTime createTime;

    // JOIN fields
    private String activityTitle;
    private String nickname;
    private String username;
}
