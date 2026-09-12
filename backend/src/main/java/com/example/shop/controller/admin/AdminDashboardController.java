package com.example.shop.controller.admin;

import com.example.shop.common.Result;
import com.example.shop.dto.vo.DashboardVO;
import com.example.shop.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台-数据看板
 */
@Tag(name = "后台-数据看板")
@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final DashboardService dashboardService;

    @Operation(summary = "看板统计（销售额/订单量/用户量/商品量/趋势/热销）")
    @GetMapping("/stats")
    public Result<DashboardVO> stats() {
        return Result.ok(dashboardService.stats());
    }
}
