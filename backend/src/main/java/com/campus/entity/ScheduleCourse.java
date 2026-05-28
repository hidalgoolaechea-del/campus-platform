package com.campus.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ScheduleCourse {
    private Long id;
    private Long userId;
    private String courseName;
    private String teacher;
    private String classroom;
    private Integer dayOfWeek;
    private String startTime;
    private String endTime;
    private Integer startWeek;
    private Integer endWeek;
    private String weekPattern;
    private String color;
    private String remarks;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
