package com.zqfarm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqfarm.common.result.Result;
import com.zqfarm.entity.Farm;
import com.zqfarm.entity.dto.FarmDTO;
import com.zqfarm.entity.enums.FarmStatus;
import com.zqfarm.service.FarmService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "农场管理", description = "农场相关接口")
@RestController
@RequestMapping("/api/farms")
@RequiredArgsConstructor
public class FarmController {

    private final FarmService farmService;

    @Operation(summary = "注册农场")
    @PostMapping
    public Result<Farm> registerFarm(
            @Valid @RequestBody FarmDTO farmDTO,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        Farm farm = farmService.registerFarm(farmDTO, userId != null ? userId : 1L);
        return Result.success(farm, "农场注册成功，等待审核");
    }

    @Operation(summary = "更新农场信息")
    @PutMapping("/{id}")
    public Result<Farm> updateFarm(
            @PathVariable Long id,
            @Valid @RequestBody FarmDTO farmDTO) {
        Farm farm = farmService.updateFarm(id, farmDTO);
        return Result.success(farm, "农场信息更新成功");
    }

    @Operation(summary = "获取农场列表")
    @GetMapping
    public Result<Page<Farm>> listFarms(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") int pageSize,
            @Parameter(description = "省份") @RequestParam(required = false) String province,
            @Parameter(description = "城市") @RequestParam(required = false) String city,
            @Parameter(description = "状态") @RequestParam(required = false) FarmStatus status) {
        Page<Farm> page = farmService.listFarms(pageNum, pageSize, province, city, status);
        return Result.success(page);
    }

    @Operation(summary = "获取农场详情")
    @GetMapping("/{id}")
    public Result<Farm> getFarm(@PathVariable Long id) {
        Farm farm = farmService.getFarmById(id);
        return Result.success(farm);
    }

    @Operation(summary = "审核通过农场")
    @PutMapping("/{id}/approve")
    public Result<Farm> approveFarm(@PathVariable Long id) {
        Farm farm = farmService.approveFarm(id);
        return Result.success(farm, "农场审核通过");
    }

    @Operation(summary = "暂停农场")
    @PutMapping("/{id}/suspend")
    public Result<Farm> suspendFarm(@PathVariable Long id) {
        Farm farm = farmService.suspendFarm(id);
        return Result.success(farm, "农场已暂停");
    }
}
