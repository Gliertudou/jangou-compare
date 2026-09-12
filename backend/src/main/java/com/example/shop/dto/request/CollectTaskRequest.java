package com.example.shop.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 后台-采集任务新增/编辑请求
 */
@Data
public class CollectTaskRequest {

    @NotBlank(message = "任务名称不能为空")
    private String name;

    @NotNull(message = "平台不能为空")
    private Long platformId;

    @NotBlank(message = "cron 表达式不能为空")
    private String cron;

    private Integer enabled;

    private Integer retryCount;

    private Integer timeoutSeconds;
}
