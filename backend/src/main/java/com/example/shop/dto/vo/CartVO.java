package com.example.shop.dto.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 购物车视图
 */
@Data
public class CartVO {

    private Long id;
    private List<CartItemVO> items;
    /** 商品总件数 */
    private Integer totalQuantity;
    /** 全部商品合计 */
    private BigDecimal totalAmount;
    /** 选中件数 */
    private Integer selectedQuantity;
    /** 选中商品合计 */
    private BigDecimal selectedAmount;
}
