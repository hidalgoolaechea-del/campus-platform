package com.campus.entity;

import lombok.Data;
import java.util.Date;

@Data
public class Message {
    private Long id;
    private Long senderId;
    private Long receiverId;
    private String content;
    private Integer isRead;
    private Date createTime;
}