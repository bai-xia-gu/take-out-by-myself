package com.baixiagu.takeout.user.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体，对应表 user
 */
@Data
public class User {

    private Long id;
    private String openid;
    private String nickname;
    private String avatarUrl;
    private String phone;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
