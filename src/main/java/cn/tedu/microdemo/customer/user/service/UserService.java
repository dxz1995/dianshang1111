package cn.tedu.microdemo.customer.user.service;

import cn.tedu.microdemo.customer.user.pojo.dto.LoginRequest;
import cn.tedu.microdemo.customer.user.pojo.dto.LoginResponse;
import cn.tedu.microdemo.customer.user.pojo.dto.RegisterRequest;
import cn.tedu.microdemo.customer.user.pojo.vo.UserVo;

/**
 * 用户服务 — 注册、登录
 */
public interface UserService {
    LoginResponse register(RegisterRequest request);
    LoginResponse login(LoginRequest request);
}
