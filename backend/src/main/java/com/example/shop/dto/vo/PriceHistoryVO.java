package com.example.shop.dto.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 历史价格视图
 */
@Data
public class PriceHistoryVO {

    private LocalDateTime capturedAt;
    private BigDecimal price;
    private BigDecimal shippingFee;
    private BigDecimal couponAmount;
    private BigDecimal finalPrice;

    /** 单平台历史点（内部使用） */
    @Data
    public static class Point {
        private LocalDateTime capturedAt;
        private BigDecimal finalPrice;
    }

    /** 多平台历史趋势（图表用） */
    @Data
    public static class PlatformSeries {
        private Long platformId;
        private String platformName;
        private Long platformProductId;
        private List<Point> points;
    }
}
