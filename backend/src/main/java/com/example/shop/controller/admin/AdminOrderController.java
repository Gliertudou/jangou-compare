package com.example.shop.controller.admin;

import com.example.shop.common.Result;
import com.example.shop.dto.request.OrderStatusUpdateRequest;
import com.example.shop.dto.vo.OrderVO;
import com.example.shop.dto.vo.PageVO;
import com.example.shop.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台-订单管理
 */
@Tag(name = "后台-订单管理")
@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;

    @Operation(summary = "订单分页")
    @GetMapping
    public Result<PageVO<OrderVO>> page(@RequestParam(defaultValue = "1") long page,
                                        @RequestParam(defaultValue = "10") long size,
                                        @RequestParam(required = false) String status,
                                        @RequestParam(required = false) String orderNo) {
        return Result.ok(orderService.adminPage(page, size, status, orderNo));
    }

    @Operation(summary = "更新订单状态（发货/完成/取消）")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id,
                                     @Valid @RequestBody OrderStatusUpdateRequest request) {
        orderService.adminUpdateStatus(id, request.getStatus());
        return Result.ok("状态已更新", null);
    }
}
