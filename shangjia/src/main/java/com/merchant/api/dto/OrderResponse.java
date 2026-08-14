package com.merchant.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "订单响应")
public class OrderResponse {

    private Long id;
    private String orderNo;
    private Long userId;
    private Long productId;
    private BigDecimal amount;
    private Integer status;
    private String statusText;
    private String shipNo;
    private LocalDateTime createdAt;
    private LocalDateTime shipDeadline;
    private LocalDateTime shippedAt;

    public static String statusToText(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待发货";
            case 1: return "已发货";
            case 2: return "已签收";
            case 3: return "已退款";
            case 4: return "已自动退款";
            default: return "未知";
        }
    }
}
