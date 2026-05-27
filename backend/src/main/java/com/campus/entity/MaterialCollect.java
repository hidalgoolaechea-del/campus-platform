package com.campus.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MaterialCollect {
    private Long id;
    private Long userId;
    private Long materialId;
    private LocalDateTime createTime;
}