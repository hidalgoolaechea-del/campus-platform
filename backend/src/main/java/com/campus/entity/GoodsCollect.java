package com.campus.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class GoodsCollect {
    private Long id;
    private Long userId;
    private Long goodsId;
    private String type;
    private LocalDateTime createTime;
}
