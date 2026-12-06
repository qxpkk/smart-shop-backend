package com.shop.controller;

import com.shop.common.Result;
import com.shop.common.UserContext;
import com.shop.dto.LoginRequest;
import com.shop.dto.RegisterRequest;
import com.shop.service.AuthService;
import com.shop.vo.LoginVO;
import com.shop.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口：注册、登录和获取当前用户信息。
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /** 注册新用户。 */
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return Result.success();
    }

    /** 登录并签发 JWT。 */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(authService.login(request));
    }

    /** 根据拦截器解析出的用户 ID 返回当前用户信息。 */
    @GetMapping("/info")
    public Result<UserVO> info() {
        return Result.success(authService.getInfo(UserContext.getUserId()));
    }
}
