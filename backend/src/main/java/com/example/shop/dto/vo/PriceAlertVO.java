package com.example.shop.dto.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 降价提醒视图
 */
@Data
public class PriceAlertVO {

    private Long id;
    private Long productId;
    private String productName;
    private String image;
    private Long platformId;
    private String platformName;
    private BigDecimal targetPrice;
    private Boolean enabled;

    /** 当前到手价（指定平台或全平台最低） */
    private BigDecimal currentFinalPrice;
    /** 当前最低价平台名 */
    private String currentPlatformName;

    private LocalDateTime lastNotifiedAt;
    private LocalDateTime createdAt;
}
