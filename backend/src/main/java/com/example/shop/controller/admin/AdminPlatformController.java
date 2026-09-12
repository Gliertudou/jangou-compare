package com.example.shop.controller.admin;

import com.example.shop.common.Result;
import com.example.shop.dto.request.PlatformRequest;
import com.example.shop.entity.Platform;
import com.example.shop.service.PlatformService;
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
 * 后台-平台管理
 */
@Tag(name = "后台-平台管理")
@RestController
@RequestMapping("/api/admin/platforms")
@RequiredArgsConstructor
public class AdminPlatformController {

    private final PlatformService platformService;

    @Operation(summary = "全部平台")
    @GetMapping
    public Result<List<Platform>> list() {
        return Result.ok(platformService.adminList());
    }

    @Operation(summary = "新增平台")
    @PostMapping
    public Result<Void> create(@Valid @RequestBody PlatformRequest request) {
        platformService.adminCreate(request);
        return Result.ok("创建成功", null);
    }

    @Operation(summary = "编辑平台")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody PlatformRequest request) {
        platformService.adminUpdate(id, request);
        return Result.ok("更新成功", null);
    }

    @Operation(summary = "删除平台")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        platformService.adminDelete(id);
        return Result.ok("已删除", null);
    }
}
