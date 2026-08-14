package com.merchant.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "商家信息响应")
public class MerchantProfileResponse {

    private Long id;
    private String phone;
    private String shopName;
    private Integer status;
    private LocalDateTime createdAt;
}
