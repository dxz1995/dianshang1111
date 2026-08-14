package com.merchant.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
@Schema(description = "发货请求")
public class ShipRequest {

    @NotBlank(message = "物流单号不能为空")
    @Schema(description = "物流单号", example = "SF1234567890")
    private String shipNo;
}
