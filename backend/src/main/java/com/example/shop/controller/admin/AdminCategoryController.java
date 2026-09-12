package com.example.shop.controller.admin;

import com.example.shop.common.Result;
import com.example.shop.dto.request.CategoryRequest;
import com.example.shop.entity.Category;
import com.example.shop.service.CategoryService;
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

import java.util.List;

/**
 * 后台-分类管理
 */
@Tag(name = "后台-分类管理")
@RestController
@RequestMapping("/api/admin/categories")
@RequiredArgsConstructor
public class AdminCategoryController {

    private final CategoryService categoryService;

    @Operation(summary = "全部分类")
    @GetMapping
    public Result<List<Category>> list() {
        return Result.ok(categoryService.adminList());
    }

    @Operation(summary = "新增分类")
    @PostMapping
    public Result<Void> create(@Valid @RequestBody CategoryRequest request) {
        categoryService.adminCreate(request);
        return Result.ok("创建成功", null);
    }

    @Operation(summary = "编辑分类")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        categoryService.adminUpdate(id, request);
        return Result.ok("更新成功", null);
    }

    @Operation(summary = "删除分类")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.adminDelete(id);
        return Result.ok("已删除", null);
    }
}
