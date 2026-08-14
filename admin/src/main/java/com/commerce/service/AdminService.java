package com.commerce.service;
import com.baomidou.mybatisplus.extension.service.IService;
import com.commerce.entity.Admin;
import com.commerce.util.Result;
import com.commerce.vo.LoginVO;

public interface AdminService extends IService<Admin> {
    Result<String> login(LoginVO loginVO);
}