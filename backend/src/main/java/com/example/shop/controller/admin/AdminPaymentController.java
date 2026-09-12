package com.example.shop.controller.admin;

import com.example.shop.common.Result;
import com.example.shop.dto.vo.PageVO;
import com.example.shop.dto.vo.PaymentVO;
import com.example.shop.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台-支付记录
 */
@Tag(name = "后台-支付记录")
@RestController
@RequestMapping("/api/admin/payments")
@RequiredArgsConstructor
public class AdminPaymentController {

    private final PaymentService paymentService;

    @Operation(summary = "支付记录分页")
    @GetMapping
    public Result<PageVO<PaymentVO>> page(@RequestParam(defaultValue = "1") long page,
                                          @RequestParam(defaultValue = "10") long size,
                                          @RequestParam(required = false) String status,
                                          @RequestParam(required = false) String orderNo) {
        return Result.ok(paymentService.adminPage(page, size, status, orderNo));
    }
}
