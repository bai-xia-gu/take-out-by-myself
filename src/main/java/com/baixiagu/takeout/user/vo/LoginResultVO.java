package com.baixiagu.takeout.user.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录返回 {token, userId, isNewUser}
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResultVO {

    private String token;
    private int expiresIn;
    private String userId;
    private String nickname;
    private String avatarUrl;
    private boolean phoneBound;
    private boolean needBindPhone;
}
