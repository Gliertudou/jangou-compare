package com.example.shop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 历史价格（平台商品每次采集一条）
 */
@Data
@TableName("price_history")
public class PriceHistory implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long platformProductId;

    private BigDecimal price;

    private BigDecimal shippingFee;

    private BigDecimal couponAmount;

    private BigDecimal finalPrice;

    /** 采集时间 */
    private LocalDateTime capturedAt;
}
