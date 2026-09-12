package com.example.shop.service;

import com.example.shop.dto.request.CartItemAddRequest;
import com.example.shop.dto.request.CartItemUpdateRequest;
import com.example.shop.dto.vo.CartVO;

/**
 * 购物车服务
 */
public interface CartService {

    /** 获取当前用户购物车（不存在则自动创建） */
    CartVO getMyCart(Long userId);

    CartVO addItem(Long userId, CartItemAddRequest request);

    CartVO updateItem(Long userId, Long itemId, CartItemUpdateRequest request);

    CartVO removeItem(Long userId, Long itemId);
}
