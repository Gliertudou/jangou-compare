package com.example.shop.dto.vo;

import lombok.Data;

import java.util.List;

/**
 * 通知分页视图（附未读数）
 */
@Data
public class NotificationPageVO {

    private List<NotificationVO> list;
    private long total;
    private long unreadCount;
}
