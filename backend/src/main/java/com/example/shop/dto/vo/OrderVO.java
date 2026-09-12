package com.example.shop.dto.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单视图（列表+详情通用）
 */
@Data
public class OrderVO {

    private Long id;
    private String orderNo;
    private Long userId;
    private String username;
    private BigDecimal totalAmount;
    private String status;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime payTime;

    /** 订单项（详情时返回） */
    private List<OrderItemVO> items;

    /* ---- 列表摘要字段 ---- */
    private Integer itemCount;
    private String firstImage;
    /** 商品摘要，如 "iPhone 15 Pro 等2件" */
    private String summary;
}
