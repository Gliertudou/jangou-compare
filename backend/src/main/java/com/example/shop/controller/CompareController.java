package com.example.shop.controller;

import com.example.shop.common.Result;
import com.example.shop.dto.vo.PlatformPriceVO;
import com.example.shop.dto.vo.PriceHistoryVO;
import com.example.shop.service.CompareService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 比价接口（公开只读）
 */
@Tag(name = "比价")
@RestController
@RequestMapping("/api/compare")
@RequiredArgsConstructor
public class CompareController {

    private final CompareService compareService;

    @Operation(summary = "商品多平台价格列表（升序，标记最低价）")
    @GetMapping("/products/{productId}/prices")
    public Result<List<PlatformPriceVO>> prices(@PathVariable Long productId) {
        return Result.ok(compareService.prices(productId));
    }

    @Operation(summary = "商品最低价平台")
    @GetMapping("/products/{productId}/lowest")
    public Result<PlatformPriceVO> lowest(@PathVariable Long productId) {
        return Result.ok(compareService.lowest(productId));
    }

    @Operation(summary = "单平台商品历史价格")
    @GetMapping("/history")
    public Result<List<PriceHistoryVO>> history(@RequestParam Long platformProductId,
                                                @RequestParam(defaultValue = "30") int days) {
        return Result.ok(compareService.history(platformProductId, days));
    }

    @Operation(summary = "商品多平台历史趋势（图表用）")
    @GetMapping("/products/{productId}/history")
    public Result<List<PriceHistoryVO.PlatformSeries>> productHistory(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "30") int days) {
        return Result.ok(compareService.productHistory(productId, days));
    }
}
