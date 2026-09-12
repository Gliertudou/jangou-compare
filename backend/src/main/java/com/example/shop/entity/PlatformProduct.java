package com.example.shop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 平台商品映射与当前价格
 */
@Data
@TableName("platform_product")
public class PlatformProduct implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long productId;

    private Long platformId;

    /** 平台侧商品名称 */
    private String platformProductName;

    /** 平台侧商品链接（演示链接） */
    private String platformProductUrl;

    /** 当前价 */
    private BigDecimal currentPrice;

    /** 运费 */
    private BigDecimal shippingFee;

    /** 优惠金额 */
    private BigDecimal couponAmount;

    /** 到手价 = 当前价 + 运费 - 优惠 */
    private BigDecimal finalPrice;

    /** 最近一次采集更新时间 */
    private LocalDateTime updateTime;

    /** 状态：1 正常 0 停用 */
    private Integer status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
