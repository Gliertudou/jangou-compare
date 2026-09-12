package com.example.shop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 采集日志
 */
@Data
@TableName("collect_log")
public class CollectLog implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long taskId;

    private Long platformId;

    /** 状态：SUCCESS / FAILED */
    private String status;

    private String message;

    /** 本次采集条数 */
    private Integer itemsCount;

    /** 耗时（毫秒） */
    private Long costMs;

    private LocalDateTime createdAt;
}
