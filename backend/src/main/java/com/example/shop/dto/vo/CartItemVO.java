package com.example.shop.dto.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 购物车项视图
 */
@Data
public class CartItemVO {

    private Long id;
    private Long productId;
    private String productName;
    private String image;
    private BigDecimal price;
    private Integer quantity;
    private Boolean selected;
    private Integer stock;
    /** 小计 = price * quantity */
    private BigDecimal subtotal;
}
