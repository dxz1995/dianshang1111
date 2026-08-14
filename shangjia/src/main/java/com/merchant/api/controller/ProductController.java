package com.merchant.api.controller;

import com.merchant.api.common.ApiResponse;
import com.merchant.api.dto.PageResult;
import com.merchant.api.dto.ProductRequest;
import com.merchant.api.dto.ProductResponse;
import com.merchant.api.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Tag(name = "商品管理")
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @Operation(summary = "上架商品")
    @PostMapping
    public ApiResponse<Long> createProduct(@Valid @RequestBody ProductRequest request) {
        Long productId = productService.createProduct(request);
        return ApiResponse.success("商品已提交审核", productId);
    }

    @Operation(summary = "编辑商品")
    @PutMapping("/{id}")
    public ApiResponse<Void> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        productService.updateProduct(id, request);
        return ApiResponse.success();
    }

    @Operation(summary = "下架商品")
    @PutMapping("/{id}/offline")
    public ApiResponse<Void> offlineProduct(@PathVariable Long id) {
        productService.offlineProduct(id);
        return ApiResponse.success();
    }

    @Operation(summary = "商家端商品列表")
    @GetMapping("/merchant")
    public ApiResponse<PageResult<ProductResponse>> listProducts(
            @Parameter(description = "状态筛选：0=待审核，1=在售，2=已下架，3=已驳回")
            @RequestParam(required = false) Integer status,
            @Parameter(description = "商品名称关键词搜索")
            @RequestParam(required = false) String keyword,
            @Parameter(description = "页码（从0开始）")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小")
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(productService.listMerchantProducts(status, keyword, page, size));
    }

    @Operation(summary = "商品详情")
    @GetMapping("/{id}")
    public ApiResponse<ProductResponse> getProductDetail(@PathVariable Long id) {
        return ApiResponse.success(productService.getProductDetail(id));
    }
}
