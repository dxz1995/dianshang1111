package com.merchant.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "分页响应")
public class PageResult<T> {

    @Schema(description = "当前页码（从0开始）")
    private int page;

    @Schema(description = "每页大小")
    private int size;

    @Schema(description = "总记录数")
    private long total;

    @Schema(description = "总页数")
    private int totalPages;

    @Schema(description = "数据列表")
    private List<T> records;

    public static <T> PageResult<T> of(Page<?> page, List<T> records) {
        return PageResult.<T>builder()
                .page(page.getNumber())
                .size(page.getSize())
                .total(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .records(records)
                .build();
    }
}
