package com.ems.controller;

import com.ems.common.Result;
import com.ems.service.DashboardService;
import com.ems.vo.DashboardVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Dashboard data controller.
 * Provides aggregated statistics for ECharts visualization.
 * All endpoints use Redis caching with 1-hour TTL.
 */
@Tag(name = "数据看板", description = "看板聚合数据接口，含部门分布、年龄段、城市、绩效、薪资等统计")
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @Operation(summary = "看板概览", description = "返回员工总数、部门数、平均薪资、平均绩效等汇总数据")
    @GetMapping("/summary")
    public Result<DashboardVO.Summary> getSummary() {
        return Result.ok(dashboardService.getSummary());
    }

    @Operation(summary = "部门人数分布", description = "各部门员工数量分布（TOP 20，用于折线图）")
    @GetMapping("/department-distribution")
    public Result<List<DashboardVO.DepartmentDistribution>> getDepartmentDistribution() {
        return Result.ok(dashboardService.getDepartmentDistribution());
    }

    @Operation(summary = "年龄分布", description = "员工年龄段分布：25以下/25-30/30-35/35-40/40以上（用于饼图）")
    @GetMapping("/age-distribution")
    public Result<List<DashboardVO.DistributionItem>> getAgeDistribution() {
        return Result.ok(dashboardService.getAgeDistribution());
    }

    @Operation(summary = "城市分布", description = "员工入职城市分布（用于饼图）")
    @GetMapping("/city-distribution")
    public Result<List<DashboardVO.DistributionItem>> getCityDistribution() {
        return Result.ok(dashboardService.getCityDistribution());
    }

    @Operation(summary = "绩效分布", description = "绩效等级S/A/B/C/D分布（用于饼图）")
    @GetMapping("/performance-distribution")
    public Result<List<DashboardVO.DistributionItem>> getPerformanceDistribution() {
        return Result.ok(dashboardService.getPerformanceDistribution());
    }

    @Operation(summary = "薪资范围分布", description = "薪资区间员工数量分布（用于饼图）")
    @GetMapping("/salary-distribution")
    public Result<List<DashboardVO.SalaryDistribution>> getSalaryDistribution() {
        return Result.ok(dashboardService.getSalaryDistribution());
    }

    @Operation(summary = "绩效趋势", description = "各考核周期的绩效统计趋势（用于柱状图）")
    @GetMapping("/performance-trend")
    public Result<List<DashboardVO.PerformanceTrend>> getPerformanceTrend() {
        return Result.ok(dashboardService.getPerformanceTrend());
    }

    @Operation(summary = "清除缓存", description = "手动清除看板数据的Redis缓存")
    @DeleteMapping("/cache")
    public Result<Void> clearCache() {
        dashboardService.clearCache();
        return Result.ok();
    }
}
