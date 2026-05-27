package com.campus.entity;

import lombok.Data;
import java.util.Date;

@Data
public class Follow {
    private Long id;
    private Long followerId;
    private Long followingId;
    private Date createTime;

    /** 关联查询时填充：我关注的人 / 我的粉丝 的用户信息，非表字段 */
    private String username;
    private String nickname;
    private String userAvatar;
}