package com.example.shop.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.shop.common.BusinessException;
import com.example.shop.dto.request.AdminUserCreateRequest;
import com.example.shop.dto.request.AdminUserUpdateRequest;
import com.example.shop.dto.request.PasswordUpdateRequest;
import com.example.shop.dto.request.ProfileUpdateRequest;
import com.example.shop.dto.vo.PageVO;
import com.example.shop.dto.vo.UserInfoVO;
import com.example.shop.entity.User;
import com.example.shop.mapper.UserMapper;
import com.example.shop.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * 用户服务实现
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final Set<String> VALID_ROLES = Set.of("USER", "ADMIN");

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserInfoVO getProfile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return toVO(user);
    }

    @Override
    public void updateProfile(Long userId, ProfileUpdateRequest request) {
        User user = requireUser(userId);
        user.setNickname(request.getNickname());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setAvatar(request.getAvatar());
        userMapper.updateById(user);
    }

    @Override
    public void updatePassword(Long userId, PasswordUpdateRequest request) {
        User user = requireUser(userId);
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码不正确");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userMapper.updateById(user);
    }

    @Override
    public PageVO<UserInfoVO> adminPage(long page, long size, String keyword) {
        Page<User> p = userMapper.selectPage(new Page<>(page, size),
                Wrappers.<User>lambdaQuery()
                        .and(StrUtil.isNotBlank(keyword), w -> w
                                .like(User::getUsername, keyword)
                                .or().like(User::getNickname, keyword))
                        .orderByDesc(User::getId));
        return PageVO.of(p, this::toVO);
    }

    @Override
    public void adminCreate(AdminUserCreateRequest request) {
        validateRole(request.getRole());
        Long count = userMapper.selectCount(
                Wrappers.<User>lambdaQuery().eq(User::getUsername, request.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(StrUtil.blankToDefault(request.getNickname(), request.getUsername()));
        user.setRole(request.getRole());
        user.setStatus(1);
        userMapper.insert(user);
    }

    @Override
    public void adminUpdate(AdminUserUpdateRequest request) {
        User user = requireUser(request.getId());
        if (StrUtil.isNotBlank(request.getNickname())) {
            user.setNickname(request.getNickname());
        }
        if (StrUtil.isNotBlank(request.getPhone())) {
            user.setPhone(request.getPhone());
        }
        if (StrUtil.isNotBlank(request.getEmail())) {
            user.setEmail(request.getEmail());
        }
        if (StrUtil.isNotBlank(request.getRole())) {
            validateRole(request.getRole());
            user.setRole(request.getRole());
        }
        if (request.getStatus() != null) {
            user.setStatus(request.getStatus());
        }
        userMapper.updateById(user);
    }

    @Override
    public void resetPassword(Long userId, String newPassword) {
        User user = requireUser(userId);
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
    }

    @Override
    public void adminDelete(Long userId) {
        User user = requireUser(userId);
        if ("ADMIN".equals(user.getRole())) {
            // 防止误删管理员：至少保留一个管理员账号
            Long adminCount = userMapper.selectCount(
                    Wrappers.<User>lambdaQuery().eq(User::getRole, "ADMIN"));
            if (adminCount <= 1) {
                throw new BusinessException("系统至少需要保留一个管理员账号");
            }
        }
        userMapper.deleteById(userId);
    }

    @Override
    public UserInfoVO toVO(User user) {
        UserInfoVO vo = new UserInfoVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        vo.setAvatar(user.getAvatar());
        vo.setRole(user.getRole());
        vo.setStatus(user.getStatus());
        vo.setCreatedAt(user.getCreatedAt());
        return vo;
    }

    private User requireUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return user;
    }

    private void validateRole(String role) {
        if (!VALID_ROLES.contains(role)) {
            throw new BusinessException("角色不合法，仅支持 USER / ADMIN");
        }
    }
}
