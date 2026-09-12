package com.example.shop.controller;

import com.example.shop.common.Result;
import com.example.shop.common.SecurityUtil;
import com.example.shop.dto.request.OrderCreateRequest;
import com.example.shop.dto.vo.OrderVO;
import com.example.shop.dto.vo.PageVO;
import com.example.shop.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 订单接口
 */
@Tag(name = "订单")
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "创建订单（items 为空则结算购物车勾选商品）")
    @PostMapping
    public Result<Long> create(@RequestBody @Valid OrderCreateRequest request) {
        return Result.ok("下单成功", orderService.create(SecurityUtil.getCurrentUserId(), request));
    }

    @Operation(summary = "我的订单列表")
    @GetMapping
    public Result<PageVO<OrderVO>> list(@RequestParam(defaultValue = "1") long page,
                                        @RequestParam(defaultValue = "10") long size,
                                        @RequestParam(required = false) String status) {
        return Result.ok(orderService.myOrders(SecurityUtil.getCurrentUserId(), page, size, status));
    }

    @Operation(summary = "订单详情")
    @GetMapping("/{id}")
    public Result<OrderVO> detail(@PathVariable Long id) {
        return Result.ok(orderService.detail(SecurityUtil.getCurrentUserId(), id));
    }

    @Operation(summary = "模拟支付")
    @PostMapping("/{id}/pay")
    public Result<Void> pay(@PathVariable Long id) {
        orderService.pay(SecurityUtil.getCurrentUserId(), id);
        return Result.ok("支付成功", null);
    }

    @Operation(summary = "取消订单")
    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        orderService.cancel(SecurityUtil.getCurrentUserId(), id);
        return Result.ok("订单已取消", null);
    }
}
