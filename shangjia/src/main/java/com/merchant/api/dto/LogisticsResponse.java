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
@Schema(description = "物流轨迹响应")
public class LogisticsResponse {

    private Long id;
    private String status;
    private String location;
    private String detail;
    private LocalDateTime occurredAt;
}
