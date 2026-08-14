package cn.tedu.microdemo.customer.user.pojo.dto;

import cn.tedu.microdemo.customer.user.pojo.vo.UserVo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录/注册响应 — 包含 JWT token、角色和用户信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private String role;
    private UserVo userInfo;

    public LoginResponse(String token, UserVo userInfo) {
        this.token = token;
        this.role = "ROLE_USER";
        this.userInfo = userInfo;
    }
}
