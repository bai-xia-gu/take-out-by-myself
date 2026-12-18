package com.baixiagu.takeout.user.service;

import com.baixiagu.takeout.user.dto.LoginRequest;
import com.baixiagu.takeout.user.vo.LoginResultVO;
import jakarta.validation.Valid;

/**
 * 用户业务接口
 */
public interface UserService {
    LoginResultVO login(LoginRequest request);
}
