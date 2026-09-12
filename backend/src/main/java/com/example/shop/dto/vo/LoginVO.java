package com.example.shop.dto.vo;

import lombok.Data;

/**
 * 登录返回视图
 */
@Data
public class LoginVO {

    private String token;
    private UserInfoVO user;
}
