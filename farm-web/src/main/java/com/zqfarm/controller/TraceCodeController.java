package com.zqfarm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqfarm.common.result.Result;
import com.zqfarm.entity.TraceCode;
import com.zqfarm.service.TraceCodeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "溯源码管理", description = "溯源码相关接口")
@RestController
@RequestMapping("/api/products/{productId}/trace-codes")
@RequiredArgsConstructor
public class TraceCodeController {

    private final TraceCodeService traceCodeService;

    @Operation(summary = "批量生成溯源码")
    @PostMapping
    public Result<List<TraceCode>> generateTraceCodes(
            @PathVariable Long productId,
            @RequestBody Map<String, Object> request) {
        Integer count = (Integer) request.getOrDefault("count", 100);
        String batchNo = (String) request.get("batchNo");

        List<TraceCode> codes = traceCodeService.batchGenerate(productId, count, batchNo);
        return Result.success(codes, "成功生成 " + codes.size() + " 个溯源码");
    }

    @Operation(summary = "获取产品溯源码列表")
    @GetMapping
    public Result<Page<TraceCode>> listTraceCodes(
            @PathVariable Long productId,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") int pageSize) {
        Page<TraceCode> page = traceCodeService.listByProductId(productId, pageNum, pageSize);
        return Result.success(page);
    }

    @Operation(summary = "根据溯源码查询详情")
    @GetMapping("/code/{code}")
    public Result<TraceCode> getTraceCodeByCode(@PathVariable String code) {
        TraceCode traceCode = traceCodeService.getByCode(code);
        return Result.success(traceCode);
    }

    @Operation(summary = "生成溯源码的二维码（Base64）")
    @GetMapping("/{id}/qrcode")
    public Result<String> generateQRCode(@PathVariable Long id) {
        String qrCodeBase64 = traceCodeService.generateQRCodeBase64(id);
        return Result.success(qrCodeBase64);
    }

    @Operation(summary = "批量导出溯源码二维码（压缩包URL）")
    @PostMapping("/export")
    public Result<Map<String, String>> exportTraceCodes(
            @PathVariable Long productId,
            @RequestBody(required = false) Map<String, Object> request) {
        String batchNo = request != null ? (String) request.get("batchNo") : null;
        Map<String, String> result = traceCodeService.exportQRCodeZip(productId, batchNo);
        return Result.success(result);
    }
}
