package com.example.shop.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 后台-更新用户请求（资料/角色/状态）
 */
@Data
public class AdminUserUpdateRequest {

    @NotNull(message = "用户 ID 不能为空")
    private Long id;

    private String nickname;

    private String phone;

    private String email;

    private String role;

    private Integer status;
}
