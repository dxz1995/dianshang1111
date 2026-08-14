package com.merchant.api.service;

import com.merchant.api.dto.AuthResponse;
import com.merchant.api.dto.LoginRequest;
import com.merchant.api.dto.RegisterRequest;

/**
 * 认证服务接口
 */
public interface AuthService {

    /** 商家注册，返回 JWT */
    AuthResponse register(RegisterRequest request);

    /** 商家登录，返回 JWT */
    AuthResponse login(LoginRequest request);
}
