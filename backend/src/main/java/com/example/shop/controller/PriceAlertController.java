package com.example.shop.controller;

import com.example.shop.common.Result;
import com.example.shop.common.SecurityUtil;
import com.example.shop.dto.request.PriceAlertRequest;
import com.example.shop.dto.request.PriceAlertUpdateRequest;
import com.example.shop.dto.vo.PriceAlertVO;
import com.example.shop.service.PriceAlertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 降价提醒接口
 */
@Tag(name = "降价提醒")
@RestController
@RequestMapping("/api/price-alerts")
@RequiredArgsConstructor
public class PriceAlertController {

    private final PriceAlertService priceAlertService;

    @Operation(summary = "设置降价提醒（同商品同平台存在则更新）")
    @PostMapping
    public Result<Void> set(@Valid @RequestBody PriceAlertRequest request) {
        priceAlertService.set(SecurityUtil.getCurrentUserId(), request);
        return Result.ok("提醒已设置", null);
    }

    @Operation(summary = "我的降价提醒")
    @GetMapping
    public Result<List<PriceAlertVO>> list(@RequestParam(required = false) Long productId) {
        return Result.ok(priceAlertService.myAlerts(SecurityUtil.getCurrentUserId(), productId));
    }

    @Operation(summary = "更新提醒（目标价/启停）")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id,
                               @Valid @RequestBody PriceAlertUpdateRequest request) {
        priceAlertService.update(SecurityUtil.getCurrentUserId(), id, request);
        return Result.ok("更新成功", null);
    }

    @Operation(summary = "删除提醒")
    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        priceAlertService.remove(SecurityUtil.getCurrentUserId(), id);
        return Result.ok("已删除", null);
    }
}
