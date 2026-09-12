package com.example.shop.service;

import com.example.shop.dto.request.AdminUserCreateRequest;
import com.example.shop.dto.request.AdminUserUpdateRequest;
import com.example.shop.dto.request.PasswordUpdateRequest;
import com.example.shop.dto.request.ProfileUpdateRequest;
import com.example.shop.dto.vo.PageVO;
import com.example.shop.dto.vo.UserInfoVO;
import com.example.shop.entity.User;

/**
 * 用户服务
 */
public interface UserService {

    UserInfoVO getProfile(Long userId);

    void updateProfile(Long userId, ProfileUpdateRequest request);

    void updatePassword(Long userId, PasswordUpdateRequest request);

    /* ---- 后台管理 ---- */

    PageVO<UserInfoVO> adminPage(long page, long size, String keyword);

    void adminCreate(AdminUserCreateRequest request);

    void adminUpdate(AdminUserUpdateRequest request);

    void resetPassword(Long userId, String newPassword);

    void adminDelete(Long userId);

    /** 实体转视图（供其他服务复用） */
    UserInfoVO toVO(User user);
}
