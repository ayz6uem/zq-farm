package com.zqfarm.controller;

import com.zqfarm.common.result.Result;
import com.zqfarm.entity.ProductionRecord;
import com.zqfarm.entity.dto.ProductionRecordDTO;
import com.zqfarm.service.ProductionRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "生产记录", description = "生产记录相关接口")
@RestController
@RequestMapping("/api/products/{productId}/production-records")
@RequiredArgsConstructor
public class ProductionRecordController {

    private final ProductionRecordService productionRecordService;

    @Operation(summary = "添加生产记录")
    @PostMapping
    public Result<ProductionRecord> createProductionRecord(
            @PathVariable Long productId,
            @Valid @RequestBody ProductionRecordDTO dto) {
        ProductionRecord record = productionRecordService.createRecord(productId, dto);
        return Result.success(record, "生产记录添加成功");
    }

    @Operation(summary = "获取产品生产记录列表")
    @GetMapping
    public Result<List<ProductionRecord>> getProductionRecords(
            @PathVariable Long productId) {
        List<ProductionRecord> records = productionRecordService.getByProductId(productId);
        return Result.success(records);
    }

    @Operation(summary = "获取生产记录详情")
    @GetMapping("/{id}")
    public Result<ProductionRecord> getProductionRecord(@PathVariable Long id) {
        ProductionRecord record = productionRecordService.getById(id);
        return Result.success(record);
    }

    @Operation(summary = "更新生产记录")
    @PutMapping("/{id}")
    public Result<ProductionRecord> updateProductionRecord(
            @PathVariable Long id,
            @Valid @RequestBody ProductionRecordDTO dto) {
        ProductionRecord record = productionRecordService.updateRecord(id, dto);
        return Result.success(record, "生产记录更新成功");
    }

    @Operation(summary = "删除生产记录")
    @DeleteMapping("/{id}")
    public Result<Void> deleteProductionRecord(@PathVariable Long id) {
        productionRecordService.removeById(id);
        return Result.success(null, "生产记录删除成功");
    }
}
