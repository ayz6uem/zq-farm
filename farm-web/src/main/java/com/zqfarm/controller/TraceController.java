package com.zqfarm.controller;

import com.zqfarm.common.result.Result;
import com.zqfarm.entity.dto.TraceDTO;
import com.zqfarm.service.TraceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "溯源查询", description = "溯源查询相关接口")
@RestController
@RequestMapping("/api/trace")
@RequiredArgsConstructor
public class TraceController {

    private final TraceService traceService;

    @Operation(summary = "溯源查询")
    @GetMapping("/{code}")
    public Result<TraceDTO> getTraceInfo(
            @PathVariable String code,
            HttpServletRequest request) {
        String ip = getClientIp(request);
        traceService.recordTraceQuery(code, ip);

        TraceDTO traceDTO = traceService.getTraceInfo(code);
        return Result.success(traceDTO);
    }

    @Operation(summary = "溯源时间线")
    @GetMapping("/{code}/timeline")
    public Result<List<TraceDTO.TimelineItem>> getTraceTimeline(
            @PathVariable String code,
            HttpServletRequest request) {
        String ip = getClientIp(request);
        traceService.recordTraceQuery(code, ip);

        List<TraceDTO.TimelineItem> timeline = traceService.getTraceTimeline(code);
        return Result.success(timeline);
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
