package com.example.shop.dto.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 数据看板统计视图
 */
@Data
public class DashboardVO {

    /** 总销售额（元） */
    private BigDecimal totalSales;
    /** 总订单量 */
    private Long totalOrders;
    /** 总用户量 */
    private Long totalUsers;
    /** 总商品量 */
    private Long totalProducts;

    /** 近 30 天销售趋势 */
    private List<TrendPoint> salesTrend;

    /** 订单状态分布 */
    private List<NameValue> orderStatus;

    /** 热销商品 TOP */
    private List<TopProduct> topProducts;

    @Data
    public static class TrendPoint {
        /** yyyy-MM-dd */
        private String date;
        private BigDecimal amount;
        private Long orders;
    }

    @Data
    public static class NameValue {
        private String name;
        private Long value;
    }

    @Data
    public static class TopProduct {
        private String name;
        private Long sales;
        private BigDecimal amount;
    }
}
