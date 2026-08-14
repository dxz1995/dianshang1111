package com.commerce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.commerce.entity.Admin;
import com.commerce.mapper.AdminMapper;
import com.commerce.service.AdminService;
import com.commerce.util.JwtUtil;
import com.commerce.util.Result;
import com.commerce.vo.LoginVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

@Service
public class AdminServiceImpl extends ServiceImpl<AdminMapper, Admin> implements AdminService {

    @Resource
    private JwtUtil jwtUtil;

    @Resource
    private AdminMapper adminMapper;

    @Override
    public Result<String> login(LoginVO loginVO) {
        LambdaQueryWrapper<Admin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Admin::getPhone, loginVO.getPhone());
        Admin admin = adminMapper.selectOne(wrapper);

        if (admin == null) {
            return Result.fail(400, "账号不存在");
        }

        String inputPwd = DigestUtils.md5DigestAsHex(loginVO.getPassword().getBytes());
        if (!admin.getPasswordHash().equals(inputPwd)) {
            return Result.fail(400, "密码错误");
        }

        if (admin.getStatus() == 0) {
            return Result.fail(400, "账号已封禁");
        }

        // 生成token返回
        String token = jwtUtil.generateToken(admin.getId(), "admin");
        return Result.success(token);
    }
}
