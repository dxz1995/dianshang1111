package com.merchant.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
@Schema(description = "修改店铺名称请求")
public class ShopNameRequest {

    @NotBlank(message = "店铺名称不能为空")
    @Size(min = 2, max = 30, message = "店铺名称2-30字")
    @Schema(description = "新店铺名称", example = "小明优选杂货铺")
    private String shopName;
}
