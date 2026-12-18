package com.baixiagu.takeout.user.controller;

import com.baixiagu.takeout.common.Result;
import com.baixiagu.takeout.user.dto.LoginRequest;
import com.baixiagu.takeout.user.service.UserService;
import com.baixiagu.takeout.user.vo.LoginResultVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 微信登录、绑定手机号
 */
@Tag(name = "登录")
@RestController
@RequestMapping("/user/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;

    @PostMapping("/login")
    public Result<LoginResultVO> login(@Valid @RequestBody LoginRequest request){
        return Result.ok(userService.login(request));
    }
}
