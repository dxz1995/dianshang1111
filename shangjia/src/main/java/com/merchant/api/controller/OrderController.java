package com.merchant.api.controller;

import com.merchant.api.common.ApiResponse;
import com.merchant.api.dto.LogisticsResponse;
import com.merchant.api.dto.OrderResponse;
import com.merchant.api.dto.PageResult;
import com.merchant.api.dto.ShipRequest;
import com.merchant.api.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

@Tag(name = "订单管理")
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "商家端订单列表")
    @GetMapping("/merchant")
    public ApiResponse<PageResult<OrderResponse>> listOrders(
            @Parameter(description = "状态筛选：0=待发货，1=已发货，2=已签收，3=已退款，4=已自动退款")
            @RequestParam(required = false) Integer status,
            @Parameter(description = "开始时间")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @Parameter(description = "结束时间")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(orderService.listMerchantOrders(status, startTime, endTime, page, size));
    }

    @Operation(summary = "待发货订单计数（红点提示）")
    @GetMapping("/merchant/unprocessed-count")
    public ApiResponse<Long> getUnprocessedCount() {
        return ApiResponse.success(orderService.getUnprocessedCount());
    }

    @Operation(summary = "发货操作")
    @PutMapping("/{id}/ship")
    public ApiResponse<Void> shipOrder(@PathVariable Long id, @Valid @RequestBody ShipRequest request) {
        orderService.shipOrder(id, request.getShipNo());
        return ApiResponse.success();
    }

    @Operation(summary = "物流信息查询")
    @GetMapping("/{id}/logistics")
    public ApiResponse<List<LogisticsResponse>> getLogistics(@PathVariable Long id) {
        return ApiResponse.success(orderService.getLogistics(id));
    }
}
