package com.example.shop.controller.admin;

import com.example.shop.common.Result;
import com.example.shop.dto.request.AdminUserCreateRequest;
import com.example.shop.dto.request.AdminUserUpdateRequest;
import com.example.shop.dto.vo.PageVO;
import com.example.shop.dto.vo.UserInfoVO;
import com.example.shop.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 后台-用户管理
 */
@Tag(name = "后台-用户管理")
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;

    @Operation(summary = "用户分页")
    @GetMapping
    public Result<PageVO<UserInfoVO>> page(@RequestParam(defaultValue = "1") long page,
                                           @RequestParam(defaultValue = "10") long size,
                                           @RequestParam(required = false) String keyword) {
        return Result.ok(userService.adminPage(page, size, keyword));
    }

    @Operation(summary = "创建用户")
    @PostMapping
    public Result<Void> create(@Valid @RequestBody AdminUserCreateRequest request) {
        userService.adminCreate(request);
        return Result.ok("创建成功", null);
    }

    @Operation(summary = "更新用户（资料/角色/状态）")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id,
                               @Valid @RequestBody AdminUserUpdateRequest request) {
        request.setId(id);
        userService.adminUpdate(request);
        return Result.ok("更新成功", null);
    }

    @Operation(summary = "重置密码")
    @PutMapping("/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long id,
                                      @RequestBody Map<String, String> body) {
        userService.resetPassword(id, body.get("newPassword"));
        return Result.ok("密码已重置", null);
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        userService.adminDelete(id);
        return Result.ok("已删除", null);
    }
}
