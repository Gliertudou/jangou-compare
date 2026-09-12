package com.example.shop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 采集任务（Quartz 调度）
 */
@Data
@TableName("collect_task")
public class CollectTask implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private Long platformId;

    /** Quartz cron 表达式（6 或 7 位） */
    private String cron;

    /** 是否启用：1 启用 0 停用 */
    private Integer enabled;

    /** 失败重试次数 */
    private Integer retryCount;

    /** 超时时间（秒） */
    private Integer timeoutSeconds;

    private LocalDateTime lastRunTime;

    private LocalDateTime nextRunTime;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
