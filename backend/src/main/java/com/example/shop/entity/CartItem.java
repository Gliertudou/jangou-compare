package com.example.shop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 购物车项
 */
@Data
@TableName("cart_item")
public class CartItem implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long cartId;

    private Long productId;

    private Integer quantity;

    /** 是否勾选：1 选中 0 未选中 */
    private Integer selected;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
