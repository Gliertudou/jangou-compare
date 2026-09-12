package com.example.shop.collector;

import com.example.shop.entity.PlatformProduct;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 模拟采集器单元测试
 */
class MockPriceCollectorTest {

    private MockPriceCollector collector;

    @BeforeEach
    void setUp() {
        collector = new MockPriceCollector();
        ReflectionTestUtils.setField(collector, "fluctuation", 0.05);
    }

    @Test
    @DisplayName("sourceType 应为 MOCK")
    void sourceType() {
        assertEquals("MOCK", collector.sourceType());
    }

    @Test
    @DisplayName("采集价格应在当前价 ±5% 范围内波动，运费/优惠取值合法")
    void collectWithinFluctuation() {
        PlatformProduct pp = new PlatformProduct();
        pp.setId(1L);
        pp.setCurrentPrice(BigDecimal.valueOf(1000));

        Set<BigDecimal> validShipping = Set.of(BigDecimal.ZERO, BigDecimal.valueOf(6), BigDecimal.valueOf(10));
        Set<BigDecimal> validCoupon = Set.of(BigDecimal.ZERO, BigDecimal.valueOf(5),
                BigDecimal.valueOf(10), BigDecimal.valueOf(20), BigDecimal.valueOf(50));

        for (int i = 0; i < 200; i++) {
            PriceData data = collector.collect(pp);
            assertNotNull(data);
            // 波动范围 [1000*0.94, 1000*1.06]（含 1 位小数舍入误差的冗余）
            assertTrue(data.getPrice().compareTo(BigDecimal.valueOf(940)) >= 0,
                    "价格不应低于下限: " + data.getPrice());
            assertTrue(data.getPrice().compareTo(BigDecimal.valueOf(1060)) <= 0,
                    "价格不应高于上限: " + data.getPrice());
            // 运费与优惠取值合法
            assertTrue(validShipping.contains(data.getShippingFee()), "运费取值非法: " + data.getShippingFee());
            assertTrue(validCoupon.contains(data.getCouponAmount()), "优惠取值非法: " + data.getCouponAmount());
        }
    }

    @Test
    @DisplayName("当前价为空时应使用默认基准价")
    void collectWithNullBasePrice() {
        PlatformProduct pp = new PlatformProduct();
        pp.setId(2L);
        PriceData data = collector.collect(pp);
        assertNotNull(data);
        assertTrue(data.getPrice().compareTo(BigDecimal.ZERO) > 0);
    }
}
