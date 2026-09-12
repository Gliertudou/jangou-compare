package com.example.shop.mapper;

import com.example.shop.dto.vo.DashboardVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 数据看板统计 Mapper
 */
@Mapper
public interface StatsMapper {

    /** 总销售额（已成功支付） */
    @Select("SELECT IFNULL(SUM(amount), 0) FROM payment WHERE status = 'SUCCESS'")
    Double sumTotalSales();

    /** 近 N 天每日销售额与订单量（按支付时间） */
    @Select("SELECT DATE_FORMAT(p.pay_time, '%Y-%m-%d') AS date, " +
            "IFNULL(SUM(p.amount), 0) AS amount, COUNT(DISTINCT p.order_id) AS orders " +
            "FROM payment p " +
            "WHERE p.status = 'SUCCESS' AND p.pay_time >= DATE_SUB(CURDATE(), INTERVAL #{days} DAY) " +
            "GROUP BY DATE_FORMAT(p.pay_time, '%Y-%m-%d') ORDER BY date")
    List<DashboardVO.TrendPoint> selectSalesTrend(int days);

    /** 订单状态分布 */
    @Select("SELECT status AS name, COUNT(*) AS value FROM orders GROUP BY status")
    List<DashboardVO.NameValue> selectOrderStatus();

    /** 热销商品 TOP N（按已支付订单） */
    @Select("SELECT oi.product_name AS name, SUM(oi.quantity) AS sales, SUM(oi.subtotal) AS amount " +
            "FROM order_item oi " +
            "INNER JOIN orders o ON o.id = oi.order_id AND o.status IN ('PAID', 'SHIPPED', 'COMPLETED') " +
            "GROUP BY oi.product_name ORDER BY amount DESC LIMIT #{top}")
    List<DashboardVO.TopProduct> selectTopProducts(int top);
}
