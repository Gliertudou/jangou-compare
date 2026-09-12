package com.example.shop.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 更新降价提醒请求
 */
@Data
public class PriceAlertUpdateRequest {

    @DecimalMin(value = "0.01", message = "目标价必须大于 0")
    private BigDecimal targetPrice;

    /** 1 启用 0 停用 */
    private Integer enabled;
}
