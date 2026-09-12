package com.example.shop.service;

import com.example.shop.dto.vo.NotificationPageVO;

/**
 * 站内通知服务
 */
public interface NotificationService {

    NotificationPageVO myNotifications(Long userId, long page, long size);

    void markRead(Long userId, Long notificationId);

    void markAllRead(Long userId);

    /** 发送通知（供采集流水线等内部调用） */
    void send(Long userId, String type, String title, String content);
}
