package com.example.shop.service;

import com.example.shop.dto.request.LoginRequest;
import com.example.shop.dto.request.RegisterRequest;
import com.example.shop.dto.vo.LoginVO;
import com.example.shop.dto.vo.UserInfoVO;

/**
 * 认证服务
 */
public interface AuthService {

    /** 注册 */
    void register(RegisterRequest request);

    /** 登录，返回 JWT 与用户信息 */
    LoginVO login(LoginRequest request);

    /** 当前登录用户信息 */
    UserInfoVO me();
}
