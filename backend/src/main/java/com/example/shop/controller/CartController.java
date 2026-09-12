package com.example.shop.controller;

import com.example.shop.common.Result;
import com.example.shop.common.SecurityUtil;
import com.example.shop.dto.request.CartItemAddRequest;
import com.example.shop.dto.request.CartItemUpdateRequest;
import com.example.shop.dto.vo.CartVO;
import com.example.shop.service.CartService;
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
import org.springframework.web.bind.annotation.RestController;

/**
 * 购物车接口
 */
@Tag(name = "购物车")
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @Operation(summary = "我的购物车")
    @GetMapping
    public Result<CartVO> myCart() {
        return Result.ok(cartService.getMyCart(SecurityUtil.getCurrentUserId()));
    }

    @Operation(summary = "加入购物车")
    @PostMapping
    public Result<CartVO> addItem(@Valid @RequestBody CartItemAddRequest request) {
        return Result.ok("已加入购物车", cartService.addItem(SecurityUtil.getCurrentUserId(), request));
    }

    @Operation(summary = "更新购物车项（数量/选中）")
    @PutMapping("/{itemId}")
    public Result<CartVO> updateItem(@PathVariable Long itemId,
                                     @RequestBody CartItemUpdateRequest request) {
        return Result.ok(cartService.updateItem(SecurityUtil.getCurrentUserId(), itemId, request));
    }

    @Operation(summary = "删除购物车项")
    @DeleteMapping("/{itemId}")
    public Result<CartVO> removeItem(@PathVariable Long itemId) {
        return Result.ok(cartService.removeItem(SecurityUtil.getCurrentUserId(), itemId));
    }
}
