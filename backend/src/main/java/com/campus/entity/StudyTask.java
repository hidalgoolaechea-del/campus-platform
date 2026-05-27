package com.campus.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class StudyTask {
    private Long id;
    private Long userId;
    private String name;
    private String type;
    private Integer plannedDuration;
    private Integer completed;
    private Integer completedDuration;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
