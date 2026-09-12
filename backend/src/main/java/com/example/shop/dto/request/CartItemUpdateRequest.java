package com.example.shop.dto.request;

import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 购物车项更新请求（数量/选中状态，均为可选）
 */
@Data
public class CartItemUpdateRequest {

    @Min(value = 1, message = "数量至少为 1")
    private Integer quantity;

    /** 1 选中 0 取消选中 */
    private Integer selected;
}
