package com.example.shop.dto.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 采集任务视图
 */
@Data
public class CollectTaskVO {

    private Long id;
    private String name;
    private Long platformId;
    private String platformName;
    private String cron;
    private Integer enabled;
    private Integer retryCount;
    private Integer timeoutSeconds;
    private LocalDateTime lastRunTime;
    private LocalDateTime nextRunTime;
    private LocalDateTime createdAt;
}
