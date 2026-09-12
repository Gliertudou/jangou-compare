package com.example.shop.collector;

import cn.hutool.core.util.RandomUtil;
import com.example.shop.entity.PlatformProduct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 模拟价格采集器（默认实现）
 * 基于当前价格生成 ±fluctuation 范围内的随机波动，仅用于演示，不发起任何网络请求。
 */
@Slf4j
@Component
public class MockPriceCollector implements PriceCollector {

    /** 波动幅度，默认 ±5% */
    @Value("${collect.mock.fluctuation:0.05}")
    private double fluctuation;

    @Override
    public String sourceType() {
        return "MOCK";
    }

    @Override
    public PriceData collect(PlatformProduct platformProduct) {
        BigDecimal base = platformProduct.getCurrentPrice() != null
                ? platformProduct.getCurrentPrice() : BigDecimal.valueOf(100);
        // 当前价 ±5% 随机波动
        double ratio = 1 + RandomUtil.randomDouble(-fluctuation, fluctuation);
        BigDecimal price = base.multiply(BigDecimal.valueOf(ratio))
                .setScale(1, RoundingMode.HALF_UP);
        if (price.compareTo(BigDecimal.valueOf(0.01)) < 0) {
            price = BigDecimal.valueOf(0.01);
        }
        // 运费：0 / 6 / 10 元随机
        BigDecimal shippingFee = BigDecimal.valueOf(
                RandomUtil.randomInt(100) < 60 ? 0 : RandomUtil.randomEle(new Integer[]{6, 10}));
        // 优惠：60% 概率无优惠，否则 5 / 10 / 20 / 50 元
        BigDecimal couponAmount = BigDecimal.ZERO;
        if (RandomUtil.randomInt(100) >= 60) {
            couponAmount = BigDecimal.valueOf(RandomUtil.randomEle(new Integer[]{5, 10, 20, 50}));
        }
        log.debug("MockPriceCollector: platformProduct={} price={} shipping={} coupon={}",
                platformProduct.getId(), price, shippingFee, couponAmount);
        return PriceData.of(price, shippingFee, couponAmount);
    }
}
