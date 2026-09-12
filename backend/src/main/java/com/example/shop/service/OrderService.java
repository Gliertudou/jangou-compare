package com.example.shop.service;

import com.example.shop.dto.request.OrderCreateRequest;
import com.example.shop.dto.vo.OrderVO;
import com.example.shop.dto.vo.PageVO;

/**
 * 订单服务
 */
public interface OrderService {

    /** 创建订单：items 为空时使用购物车已勾选商品 */
    Long create(Long userId, OrderCreateRequest request);

    PageVO<OrderVO> myOrders(Long userId, long page, long size, String status);

    OrderVO detail(Long userId, Long orderId);

    /** 模拟支付：生成支付记录并置为成功 */
    void pay(Long userId, Long orderId);

    /** 取消订单（仅待支付） */
    void cancel(Long userId, Long orderId);

    /* ---- 后台 ---- */

    PageVO<OrderVO> adminPage(long page, long size, String status, String orderNo);

    void adminUpdateStatus(Long orderId, String status);
}
