package com.example.shop.dto.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户信息视图
 */
@Data
public class UserInfoVO {

    private Long id;
    private String username;
    private String nickname;
    private String phone;
    private String email;
    private String avatar;
    private String role;
    private Integer status;
    private LocalDateTime createdAt;
}
