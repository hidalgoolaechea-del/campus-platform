package com.campus.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PostCollect {
    private Long id;
    private Long userId;
    private Long postId;
    private String type;
    private LocalDateTime createTime;
}
