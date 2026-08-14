package com.merchant.api.controller;

import com.merchant.api.common.ApiResponse;
import com.merchant.api.dto.MerchantProfileResponse;
import com.merchant.api.dto.MerchantStatsResponse;
import com.merchant.api.dto.ShopNameRequest;
import com.merchant.api.service.MerchantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Tag(name = "商家信息")
@RestController
@RequestMapping("/api/merchant")
@RequiredArgsConstructor
public class MerchantController {

    private final MerchantService merchantService;

    @Operation(summary = "获取当前商家信息")
    @GetMapping("/profile")
    public ApiResponse<MerchantProfileResponse> getProfile() {
        return ApiResponse.success(merchantService.getProfile());
    }

    @Operation(summary = "修改店铺名称")
    @PutMapping("/shop-name")
    public ApiResponse<Void> updateShopName(@Valid @RequestBody ShopNameRequest request) {
        merchantService.updateShopName(request.getShopName());
        return ApiResponse.success();
    }

    @Operation(summary = "获取工作台统计数据")
    @GetMapping("/stats")
    public ApiResponse<MerchantStatsResponse> getStats() {
        return ApiResponse.success(merchantService.getStats());
    }
}
