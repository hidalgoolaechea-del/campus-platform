package com.campus.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserCareerReport {
    private Long id;
    private Long userId;
    private String reportType;
    private String content;
    private LocalDateTime createTime;
}
