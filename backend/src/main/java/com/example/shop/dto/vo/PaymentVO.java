package com.example.shop.dto.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付记录视图
 */
@Data
public class PaymentVO {

    private Long id;
    private Long orderId;
    private String orderNo;
    private Long userId;
    private String username;
    private BigDecimal amount;
    private String status;
    private String payMethod;
    private LocalDateTime payTime;
    private LocalDateTime createdAt;
}
