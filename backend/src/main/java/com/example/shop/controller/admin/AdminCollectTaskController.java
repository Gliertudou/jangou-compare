package com.example.shop.controller.admin;

import com.example.shop.common.Result;
import com.example.shop.dto.request.CollectTaskRequest;
import com.example.shop.dto.vo.CollectTaskVO;
import com.example.shop.dto.vo.PageVO;
import com.example.shop.service.CollectTaskService;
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

/**
 * 后台-采集任务管理
 */
@Tag(name = "后台-采集任务")
@RestController
@RequestMapping("/api/admin/collect-tasks")
@RequiredArgsConstructor
public class AdminCollectTaskController {

    private final CollectTaskService collectTaskService;

    @Operation(summary = "采集任务分页")
    @GetMapping
    public Result<PageVO<CollectTaskVO>> page(@RequestParam(defaultValue = "1") long page,
                                              @RequestParam(defaultValue = "10") long size) {
        return Result.ok(collectTaskService.adminPage(page, size));
    }

    @Operation(summary = "新增采集任务")
    @PostMapping
    public Result<Void> create(@Valid @RequestBody CollectTaskRequest request) {
        collectTaskService.adminCreate(request);
        return Result.ok("创建成功", null);
    }

    @Operation(summary = "编辑采集任务（自动重新调度）")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody CollectTaskRequest request) {
        collectTaskService.adminUpdate(id, request);
        return Result.ok("更新成功", null);
    }

    @Operation(summary = "删除采集任务")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        collectTaskService.adminDelete(id);
        return Result.ok("已删除", null);
    }

    @Operation(summary = "手动触发一次执行（异步）")
    @PostMapping("/{id}/run")
    public Result<Void> run(@PathVariable Long id) {
        collectTaskService.runManually(id);
        return Result.ok("已触发执行，请稍后查看采集日志", null);
    }
}
