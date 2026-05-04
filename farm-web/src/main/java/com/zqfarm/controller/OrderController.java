package com.zqfarm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqfarm.common.result.Result;
import com.zqfarm.entity.CustomerOrder;
import com.zqfarm.entity.dto.OrderDTO;
import com.zqfarm.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "订单管理", description = "订单相关接口")
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "下单")
    @PostMapping
    public Result<CustomerOrder> createOrder(
            @Valid @RequestBody OrderDTO orderDTO,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        CustomerOrder order = orderService.createOrder(orderDTO, userId != null ? userId : 1L);
        return Result.success(order, "下单成功");
    }

    @Operation(summary = "我的订单")
    @GetMapping("/mine")
    public Result<Page<CustomerOrder>> getMyOrders(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") int pageSize,
            @Parameter(description = "订单状态") @RequestParam(required = false) String status,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        Page<CustomerOrder> page = orderService.getCustomerOrders(userId != null ? userId : 1L, pageNum, pageSize, status);
        return Result.success(page);
    }

    @Operation(summary = "获取订单详情")
    @GetMapping("/{id}")
    public Result<CustomerOrder> getOrder(@PathVariable Long id) {
        CustomerOrder order = orderService.getOrderById(id);
        return Result.success(order);
    }

    @Operation(summary = "确认订单")
    @PutMapping("/{id}/confirm")
    public Result<CustomerOrder> confirmOrder(@PathVariable Long id) {
        CustomerOrder order = orderService.confirmOrder(id);
        return Result.success(order, "订单已确认");
    }

    @Operation(summary = "发货")
    @PutMapping("/{id}/ship")
    public Result<CustomerOrder> shipOrder(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        String trackingNo = request.get("trackingNo");
        String logisticsCompany = request.get("logisticsCompany");
        CustomerOrder order = orderService.shipOrder(id, trackingNo, logisticsCompany);
        return Result.success(order, "发货成功");
    }

    @Operation(summary = "收货")
    @PutMapping("/{id}/deliver")
    public Result<CustomerOrder> deliverOrder(@PathVariable Long id) {
        CustomerOrder order = orderService.deliverOrder(id);
        return Result.success(order, "收货成功");
    }

    @Operation(summary = "取消订单")
    @PutMapping("/{id}/cancel")
    public Result<CustomerOrder> cancelOrder(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        CustomerOrder order = orderService.cancelOrder(id, userId != null ? userId : 1L);
        return Result.success(order, "订单已取消");
    }

    @Operation(summary = "评价订单")
    @PostMapping("/{id}/review")
    public Result<Void> reviewOrder(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        Integer rating = (Integer) request.get("rating");
        String content = (String) request.get("content");
        String images = request.get("images") != null ? request.get("images").toString() : null;

        orderService.reviewOrder(id, userId != null ? userId : 1L, rating, content, images);
        return Result.success(null, "评价成功");
    }
}
