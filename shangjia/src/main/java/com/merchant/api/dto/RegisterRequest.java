package com.merchant.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@Data
@Schema(description = "商家注册请求")
public class RegisterRequest {

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    @Schema(description = "11位手机号", example = "13800138000")
    private String phone;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 32, message = "密码长度6-32位")
    @Schema(description = "密码", example = "123456")
    private String password;

    @NotBlank(message = "店铺名称不能为空")
    @Size(min = 2, max = 30, message = "店铺名称2-30字")
    @Schema(description = "店铺名称", example = "小明杂货铺")
    private String shopName;
}
