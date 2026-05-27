package com.campus.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Goods {
    private Long id;
    private Long userId;
    private Long categoryId;
    private String title;
    private String description;
    private String images;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private String itemCondition;
    private String location;
    private String contact;
    private Integer viewCount;
    private Integer likeCount;
    private Integer collectCount;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    private String categoryName;
    private String username;
    private String userAvatar;
    private String nickname;
}
