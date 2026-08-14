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
@Schema(description = "商品响应")
public class ProductResponse {

    private Long id;
    private Long merchantId;
    private String name;
    private Long categoryId;
    private BigDecimal price;
    private String images;      // JSON数组字符串
    private String tags;        // JSON数组字符串
    private String description;
    private Integer status;     // 0=待审核，1=在售，2=已下架，3=已驳回
    private String statusText;  // 状态中文描述
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static String statusToText(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待审核";
            case 1: return "在售";
            case 2: return "已下架";
            case 3: return "已驳回";
            default: return "未知";
        }
    }
}
