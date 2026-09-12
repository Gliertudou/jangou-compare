package com.example.shop.dto.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 采集日志视图
 */
@Data
public class CollectLogVO {

    private Long id;
    private Long taskId;
    private String taskName;
    private Long platformId;
    private String platformName;
    private String status;
    private String message;
    private Integer itemsCount;
    private Long costMs;
    private LocalDateTime createdAt;
}
