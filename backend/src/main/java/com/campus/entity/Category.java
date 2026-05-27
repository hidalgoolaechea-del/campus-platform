package com.campus.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Category {
    private Long id;
    private String name;
    private String type;
    private String icon;
    private Integer sort;
    private LocalDateTime createTime;
}
