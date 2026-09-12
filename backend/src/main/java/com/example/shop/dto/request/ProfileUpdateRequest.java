package com.example.shop.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 个人资料更新请求
 */
@Data
public class ProfileUpdateRequest {

    @NotBlank(message = "昵称不能为空")
    @Size(max = 20, message = "昵称最长 20 个字符")
    private String nickname;

    @Size(max = 20, message = "手机号格式不正确")
    private String phone;

    @Size(max = 50, message = "邮箱最长 50 个字符")
    private String email;

    private String avatar;
}
