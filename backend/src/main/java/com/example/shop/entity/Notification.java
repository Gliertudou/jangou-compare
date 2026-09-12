package com.example.shop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 站内通知
 */
@Data
@TableName("notification")
public class Notification implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    /** 类型：PRICE_DROP 降价提醒 / SYSTEM 系统通知 */
    private String type;

    private String title;

    private String content;

    /** 是否已读：1 已读 0 未读 */
    private Integer isRead;

    private LocalDateTime createdAt;
}
