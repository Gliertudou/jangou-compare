package com.example.shop.dto.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 站内通知视图
 */
@Data
public class NotificationVO {

    private Long id;
    private String type;
    private String title;
    private String content;
    private Integer isRead;
    private LocalDateTime createdAt;
}
