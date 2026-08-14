package cn.tedu.microdemo.customer.user.service.impl;

import cn.tedu.microdemo.customer.user.mapper.UserMapper;
import cn.tedu.microdemo.customer.user.pojo.dto.LoginRequest;
import cn.tedu.microdemo.customer.user.pojo.dto.LoginResponse;
import cn.tedu.microdemo.customer.user.pojo.dto.RegisterRequest;
import cn.tedu.microdemo.customer.user.pojo.entity.User;
import cn.tedu.microdemo.customer.user.pojo.vo.UserVo;
import cn.tedu.microdemo.customer.user.service.UserService;
import cn.tedu.microdemo.customer.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 用户服务实现 — 注册校验手机号唯一性并 BCrypt 加密密码；登录校验密码并签发 JWT
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public LoginResponse register(RegisterRequest request) {
        User exist = userMapper.selectByPhone(request.getPhone());
        if (exist != null) {
            throw new IllegalArgumentException("手机号已注册");
        }

        User user = new User();
        user.setPhone(request.getPhone());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname());
        user.setStatus(1);
        user.setCreatedAt(LocalDateTime.now());
        userMapper.insert(user);

        String token = JwtUtil.generateToken(user.getId(), user.getPhone());
        return new LoginResponse(token, toVo(user));
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        User user = userMapper.selectByPhone(request.getPhone());
        if (user == null) {
            throw new IllegalArgumentException("手机号或密码错误");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("手机号或密码错误");
        }

        String token = JwtUtil.generateToken(user.getId(), user.getPhone());

        return new LoginResponse(token, toVo(user));
    }

    private UserVo toVo(User user) {
        UserVo vo = new UserVo();
        vo.setId(user.getId());
        vo.setPhone(user.getPhone());
        vo.setNickname(user.getNickname());
        vo.setStatus(user.getStatus());
        vo.setCreatedAt(user.getCreatedAt());
        return vo;
    }
}
