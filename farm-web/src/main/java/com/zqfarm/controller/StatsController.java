package com.zqfarm.controller;

import com.zqfarm.common.result.Result;
import com.zqfarm.service.StatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "数据统计", description = "数据统计相关接口")
@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    @Operation(summary = "获取全部统计数据")
    @GetMapping
    public Result<Map<String, Object>> getAllStats() {
        Map<String, Object> stats = statsService.getAllStats();
        return Result.success(stats);
    }

    @Operation(summary = "产品销量排行")
    @GetMapping("/products/sales-rank")
    public Result<List<Map<String, Object>>> getProductSalesRank(
            @RequestParam(defaultValue = "10") int limit) {
        List<Map<String, Object>> rank = statsService.getProductSalesRank(limit);
        return Result.success(rank);
    }

    @Operation(summary = "农场销售排行")
    @GetMapping("/farms/sales-rank")
    public Result<List<Map<String, Object>>> getFarmSalesRank(
            @RequestParam(defaultValue = "10") int limit) {
        List<Map<String, Object>> rank = statsService.getFarmSalesRank(limit);
        return Result.success(rank);
    }

    @Operation(summary = "溯源查询量统计")
    @GetMapping("/trace-queries")
    public Result<Map<String, Object>> getTraceQueryStats(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Map<String, Object> stats = statsService.getTraceQueryStats(startDate, endDate);
        return Result.success(stats);
    }

    @Operation(summary = "各品类分布统计")
    @GetMapping("/category-distribution")
    public Result<List<Map<String, Object>>> getCategoryDistribution() {
        List<Map<String, Object>> distribution = statsService.getCategoryDistribution();
        return Result.success(distribution);
    }

    @Operation(summary = "订单状态分布")
    @GetMapping("/orders/status-distribution")
    public Result<List<Map<String, Object>>> getOrderStatusDistribution() {
        List<Map<String, Object>> distribution = statsService.getOrderStatusDistribution();
        return Result.success(distribution);
    }

    @Operation(summary = "农场状态分布")
    @GetMapping("/farms/status-distribution")
    public Result<List<Map<String, Object>>> getFarmStatusDistribution() {
        List<Map<String, Object>> distribution = statsService.getFarmStatusDistribution();
        return Result.success(distribution);
    }
}
