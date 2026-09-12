package com.example.shop.collector;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 采集到的价格数据
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PriceData {

    /** 当前价 */
    private BigDecimal price;

    /** 运费 */
    private BigDecimal shippingFee;

    /** 优惠金额 */
    private BigDecimal couponAmount;

    public static PriceData of(BigDecimal price, BigDecimal shippingFee, BigDecimal couponAmount) {
        return new PriceData(price, shippingFee, couponAmount);
    }
}
