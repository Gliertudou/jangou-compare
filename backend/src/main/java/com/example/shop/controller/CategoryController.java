package com.example.shop.controller;

import com.example.shop.common.Result;
import com.example.shop.entity.Category;
import com.example.shop.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 分类接口（用户端只读）
 */
@Tag(name = "分类")
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @Operation(summary = "启用的分类列表")
    @GetMapping
    public Result<List<Category>> list() {
        return Result.ok(categoryService.listEnabled());
    }
}
