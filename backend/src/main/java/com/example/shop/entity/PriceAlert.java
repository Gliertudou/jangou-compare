package com.example.shop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 降价提醒
 */
@Data
@TableName("price_alert")
public class PriceAlert implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long productId;

    /** 指定平台（为空表示任一平台达到目标价即提醒） */
    private Long platformId;

    /** 目标到手价 */
    private BigDecimal targetPrice;

    /** 是否启用：1 启用 0 停用 */
    private Integer enabled;

    /** 最近一次通知时间（避免重复通知） */
    private LocalDateTime lastNotifiedAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
