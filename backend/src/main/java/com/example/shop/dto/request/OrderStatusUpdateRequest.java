package com.example.shop.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 后台-订单状态更新请求
 */
@Data
public class OrderStatusUpdateRequest {

    @NotBlank(message = "状态不能为空")
    private String status;
}
