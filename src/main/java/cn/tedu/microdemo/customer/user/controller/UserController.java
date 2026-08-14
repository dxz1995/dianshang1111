package cn.tedu.microdemo.customer.user.controller;

import cn.tedu.microdemo.customer.common.Result;
import cn.tedu.microdemo.customer.user.pojo.dto.LoginRequest;
import cn.tedu.microdemo.customer.user.pojo.dto.LoginResponse;
import cn.tedu.microdemo.customer.user.pojo.dto.RegisterRequest;
import cn.tedu.microdemo.customer.user.pojo.vo.UserVo;
import cn.tedu.microdemo.customer.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户接口 — 注册 /api/user/register，登录 /api/user/login
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public Result<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        return Result.success(userService.register(request));
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(userService.login(request));
    }
}
