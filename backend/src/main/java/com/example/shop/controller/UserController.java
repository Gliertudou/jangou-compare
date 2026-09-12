package com.example.shop.controller;

import com.example.shop.common.Result;
import com.example.shop.common.SecurityUtil;
import com.example.shop.dto.request.PasswordUpdateRequest;
import com.example.shop.dto.request.ProfileUpdateRequest;
import com.example.shop.dto.vo.UserInfoVO;
import com.example.shop.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 个人中心
 */
@Tag(name = "个人中心")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "我的资料")
    @GetMapping("/me")
    public Result<UserInfoVO> me() {
        return Result.ok(userService.getProfile(SecurityUtil.getCurrentUserId()));
    }

    @Operation(summary = "更新资料")
    @PutMapping("/me")
    public Result<Void> updateProfile(@Valid @RequestBody ProfileUpdateRequest request) {
        userService.updateProfile(SecurityUtil.getCurrentUserId(), request);
        return Result.ok("更新成功", null);
    }

    @Operation(summary = "修改密码")
    @PutMapping("/me/password")
    public Result<Void> updatePassword(@Valid @RequestBody PasswordUpdateRequest request) {
        userService.updatePassword(SecurityUtil.getCurrentUserId(), request);
        return Result.ok("密码修改成功", null);
    }
}
