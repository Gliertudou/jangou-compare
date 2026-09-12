package com.example.shop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 比价平台（京东/天猫/拼多多/苏宁/唯品会，仅演示命名）
 */
@Data
@TableName("platform")
public class Platform implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    /** 平台编码（唯一），如 JD / TM / PDD / SN / VIP */
    private String code;

    /** 品牌色（前端展示用） */
    private String logo;

    /** 价格来源类型：MOCK 模拟 / OPEN_API 开放接口 / PUBLIC_PAGE 有限公开页面(默认关闭) */
    private String sourceType;

    private String baseUrl;

    /** 状态：1 启用 0 停用 */
    private Integer status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
