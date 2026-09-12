package com.example.shop.dto.request;

import lombok.Data;

import java.util.List;

/**
 * 创建订单请求：
 * - items 非空：直接按指定商品下单（立即购买）
 * - items 为空：使用购物车中已勾选的商品结算
 */
@Data
public class OrderCreateRequest {

    private List<OrderItemInput> items;

    private String remark;

    /** 是否来源购物车结算（items 为空时生效，默认 true） */
    private Boolean fromCart = true;

    @Data
    public static class OrderItemInput {
        private Long productId;
        private Integer quantity;
    }
}
