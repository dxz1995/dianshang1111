package cn.tedu.microdemo.customer.user.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 注册请求体
 */
@Data
public class RegisterRequest {
    @NotBlank(message = "手机号不能为空")
    private String phone;
    @NotBlank(message = "密码不能为空")
    private String password;
    @NotBlank(message = "昵称不能为空")
    private String nickname;
}
