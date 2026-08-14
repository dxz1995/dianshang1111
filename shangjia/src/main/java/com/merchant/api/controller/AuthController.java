package com.merchant.api.controller;

import com.merchant.api.common.ApiResponse;
import com.merchant.api.dto.AuthResponse;
import com.merchant.api.dto.LoginRequest;
import com.merchant.api.dto.RegisterRequest;
import com.merchant.api.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Tag(name = "认证", description = "商家注册与登录")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "商家注册")
    @PostMapping("/merchant/register")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.success(authService.register(request));
    }

    @Operation(summary = "商家登录")
    @PostMapping("/merchant/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success(authService.login(request));
    }
}
