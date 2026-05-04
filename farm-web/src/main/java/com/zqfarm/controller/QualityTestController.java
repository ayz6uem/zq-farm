package com.zqfarm.controller;

import com.zqfarm.common.result.Result;
import com.zqfarm.entity.QualityTest;
import com.zqfarm.entity.dto.QualityTestDTO;
import com.zqfarm.service.QualityTestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "质检报告", description = "质检报告相关接口")
@RestController
@RequestMapping("/api/products/{productId}/quality-tests")
@RequiredArgsConstructor
public class QualityTestController {

    private final QualityTestService qualityTestService;

    @Operation(summary = "录入质检结果")
    @PostMapping
    public Result<QualityTest> createQualityTest(
            @PathVariable Long productId,
            @Valid @RequestBody QualityTestDTO dto) {
        QualityTest test = qualityTestService.createTest(productId, dto);
        return Result.success(test, "质检报告录入成功");
    }

    @Operation(summary = "获取产品质检报告列表")
    @GetMapping
    public Result<List<QualityTest>> getQualityTests(
            @PathVariable Long productId) {
        List<QualityTest> tests = qualityTestService.getByProductId(productId);
        return Result.success(tests);
    }

    @Operation(summary = "获取质检报告详情")
    @GetMapping("/{id}")
    public Result<QualityTest> getQualityTest(@PathVariable Long id) {
        QualityTest test = qualityTestService.getById(id);
        return Result.success(test);
    }

    @Operation(summary = "更新质检报告")
    @PutMapping("/{id}")
    public Result<QualityTest> updateQualityTest(
            @PathVariable Long id,
            @Valid @RequestBody QualityTestDTO dto) {
        QualityTest test = qualityTestService.updateTest(id, dto);
        return Result.success(test, "质检报告更新成功");
    }

    @Operation(summary = "删除质检报告")
    @DeleteMapping("/{id}")
    public Result<Void> deleteQualityTest(@PathVariable Long id) {
        qualityTestService.removeById(id);
        return Result.success(null, "质检报告删除成功");
    }
}
