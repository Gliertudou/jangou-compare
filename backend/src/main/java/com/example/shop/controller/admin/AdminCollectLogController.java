package com.example.shop.controller.admin;

import com.example.shop.common.Result;
import com.example.shop.dto.vo.CollectLogVO;
import com.example.shop.dto.vo.PageVO;
import com.example.shop.service.CollectTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台-采集日志
 */
@Tag(name = "后台-采集日志")
@RestController
@RequestMapping("/api/admin/collect-logs")
@RequiredArgsConstructor
public class AdminCollectLogController {

    private final CollectTaskService collectTaskService;

    @Operation(summary = "采集日志分页")
    @GetMapping
    public Result<PageVO<CollectLogVO>> page(@RequestParam(defaultValue = "1") long page,
                                             @RequestParam(defaultValue = "10") long size,
                                             @RequestParam(required = false) Long taskId,
                                             @RequestParam(required = false) Long platformId,
                                             @RequestParam(required = false) String status) {
        return Result.ok(collectTaskService.logPage(page, size, taskId, platformId, status));
    }
}
