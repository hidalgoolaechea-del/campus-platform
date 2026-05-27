package com.campus.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class StudyClock {
    private Long id;
    private Long userId;
    private LocalDate clockDate;
    private LocalDateTime clockTime;
    private Integer duration;
    private Integer continuousDays;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
