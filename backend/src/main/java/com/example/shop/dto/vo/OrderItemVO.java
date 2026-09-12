package com.example.shop.dto.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单项视图
 */
@Data
public class OrderItemVO {

    private Long productId;
    private String productName;
    private String image;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal subtotal;
}
