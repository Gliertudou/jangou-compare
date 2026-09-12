package com.example.shop.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.shop.common.BusinessException;
import com.example.shop.common.JwtUtil;
import com.example.shop.common.SecurityUtil;
import com.example.shop.dto.request.LoginRequest;
import com.example.shop.dto.request.RegisterRequest;
import com.example.shop.dto.vo.LoginVO;
import com.example.shop.dto.vo.UserInfoVO;
import com.example.shop.entity.User;
import com.example.shop.mapper.UserMapper;
import com.example.shop.service.AuthService;
import com.example.shop.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 认证服务实现
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final UserService userService;

    @Override
    public void register(RegisterRequest request) {
        Long count = userMapper.selectCount(
                Wrappers.<User>lambdaQuery().eq(User::getUsername, request.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname() != null && !request.getNickname().isBlank()
                ? request.getNickname() : request.getUsername());
        user.setRole("USER");
        user.setStatus(1);
        userMapper.insert(user);
    }

    @Override
    public LoginVO login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        } catch (DisabledException e) {
            throw new BusinessException(403, "账号已被禁用，请联系管理员");
        } catch (BadCredentialsException e) {
            throw new BusinessException("用户名或密码错误");
        } catch (AuthenticationException e) {
            throw new BusinessException("登录失败：" + e.getMessage());
        }
        User user = userMapper.selectOne(
                Wrappers.<User>lambdaQuery().eq(User::getUsername, request.getUsername()));
        LoginVO vo = new LoginVO();
        vo.setToken(jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole()));
        vo.setUser(userService.toVO(user));
        return vo;
    }

    @Override
    public UserInfoVO me() {
        return userService.getProfile(SecurityUtil.getCurrentUserId());
    }
}
