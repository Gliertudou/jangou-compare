package com.example.shop.dto.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 平台商品价格视图（比价）
 */
@Data
public class PlatformPriceVO {

    private Long platformId;
    private String platformName;
    private String platformCode;
    private String platformLogo;

    private Long platformProductId;
    private String platformProductName;
    private String url;

    private BigDecimal currentPrice;
    private BigDecimal shippingFee;
    private BigDecimal couponAmount;
    /** 到手价 */
    private BigDecimal finalPrice;
    private LocalDateTime updateTime;

    /** 是否最低价 */
    private Boolean lowest;
}
