package com.shop.service;

import com.shop.dto.LoginRequest;
import com.shop.dto.RegisterRequest;
import com.shop.vo.LoginVO;
import com.shop.vo.UserVO;

/**
 * 认证与用户信息服务。
 */
public interface AuthService {

    /** 校验用户名唯一性并创建 BCrypt 加密的账号。 */
    void register(RegisterRequest request);

    /** 校验账号密码并返回 JWT 与用户信息。 */
    LoginVO login(LoginRequest request);

    /** 获取当前登录用户信息。 */
    UserVO getInfo(Long userId);
}
