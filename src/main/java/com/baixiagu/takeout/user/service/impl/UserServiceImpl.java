package com.baixiagu.takeout.user.service.impl;

import com.baixiagu.takeout.auth.JwtProperties;
import com.baixiagu.takeout.auth.JwtService;
import com.baixiagu.takeout.user.dto.LoginRequest;
import com.baixiagu.takeout.user.entity.User;
import com.baixiagu.takeout.user.mapper.UserMapper;
import com.baixiagu.takeout.user.service.UserService;
import com.baixiagu.takeout.user.vo.LoginResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户业务实现
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserMapper userMapper;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginResultVO login(LoginRequest request) {
        String openid = "mock_" + request.getCode().trim();
        User user = userMapper.selectByOpenid(openid);
        if(user == null) {
            User created = new User();
            created.setOpenid(openid);
            created.setNickname("微信用户");
            created.setAvatarUrl("/static/avatar/default.png");
            userMapper.insert(created);   // 回填 id
            user = created;
        }
        String token = jwtService.issueUser(user.getId());
        boolean phoneBound = user.getPhone() != null && !user.getPhone().isBlank();
        return LoginResultVO.builder()
                .token(token)
                .expiresIn((int) jwtProperties.getExpireMillis())
                .userId(String.valueOf(user.getId()))
                .nickname(user.getNickname())
                .avatarUrl(user.getAvatarUrl())
                .phoneBound(phoneBound)
                .needBindPhone(!phoneBound)
                .build();
    }


}
