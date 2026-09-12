package com.example.shop.common;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;

/**
 * 当前登录用户信息（JWT 解析后存入 SecurityContext 的 principal）
 */
@Data
@AllArgsConstructor
public class LoginUser implements Serializable {

    private Long userId;
    private String username;
    /** USER / ADMIN */
    private String role;

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }
}
