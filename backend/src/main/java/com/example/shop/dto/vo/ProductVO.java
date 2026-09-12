package com.example.shop.dto.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品视图（列表/详情），附带比价信息
 */
@Data
public class ProductVO {

    private Long id;
    private String name;
    private Long categoryId;
    private String categoryName;
    private String image;
    private String description;
    private BigDecimal price;
    private Integer stock;
    private Integer status;
    private LocalDateTime createdAt;

    /** 全平台最低到手价 */
    private BigDecimal lowestFinalPrice;
    /** 最低价平台名称 */
    private String lowestPlatformName;
    /** 比价平台数量 */
    private Integer platformCount;
}
