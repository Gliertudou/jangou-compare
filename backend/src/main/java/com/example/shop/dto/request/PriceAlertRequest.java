package com.example.shop.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 设置降价提醒请求（同一用户+商品+平台视为同一条，存在则更新目标价）
 */
@Data
public class PriceAlertRequest {

    @NotNull(message = "商品 ID 不能为空")
    private Long productId;

    /** 指定平台（为空表示任一平台） */
    private Long platformId;

    @NotNull(message = "目标价不能为空")
    @DecimalMin(value = "0.01", message = "目标价必须大于 0")
    private BigDecimal targetPrice;
}
