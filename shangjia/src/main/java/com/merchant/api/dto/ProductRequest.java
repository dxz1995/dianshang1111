package com.merchant.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "商品创建/编辑请求")
public class ProductRequest {

    @NotBlank(message = "商品名称不能为空")
    @Size(min = 1, max = 60, message = "商品名称1-60字")
    @Schema(description = "商品名称", example = "春季新款T恤")
    private String name;

    @NotNull(message = "商品类型不能为空")
    @Schema(description = "分类ID", example = "1")
    private Long categoryId;

    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格必须大于0")
    @Digits(integer = 8, fraction = 2, message = "价格最多两位小数")
    @Schema(description = "价格", example = "99.00")
    private BigDecimal price;

    @Schema(description = "图片URL列表", example = "[\"https://oss.example.com/img1.jpg\"]")
    private List<String> images;

    @Schema(description = "标签列表", example = "[\"新品\", \"热卖\"]")
    private List<String> tags;

    @Schema(description = "商品描述", example = "这是一款春季新款T恤...")
    private String description;
}
