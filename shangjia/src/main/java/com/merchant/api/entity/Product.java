package com.merchant.api.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品实体 —— 核心业务表
 * <p>
 * 状态流转：0(待审核) → 1(在售) → 2(已下架)
 *           0(待审核) → 3(已驳回) → 0(待审核，商家修改后重新提交)
 * 关键属性（price/categoryId）变更触发重新审核。
 * images 和 tags 使用 JSON 列存储数组。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 商家ID —— 多租户隔离键 */
    @Column(name = "merchant_id", nullable = false)
    @JsonIgnore
    private Long merchantId;

    @Column(nullable = false, length = 60)
    private String name;

    @Column(name = "category_id", nullable = false)
    private Long categoryId;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    /** 图片URL数组，JSON 列：[ "https://img1.jpg", "https://img2.jpg" ] */
    @Column(columnDefinition = "json")
    private String images;

    /** 标签数组，JSON 列：[ "新品", "热卖" ] */
    @Column(columnDefinition = "json")
    private String tags;

    @Column(columnDefinition = "text")
    private String description;

    /**
     * 商品状态：
     * 0 = 待审核，1 = 在售，2 = 已下架，3 = 已驳回
     */
    @Column(nullable = false)
    @Builder.Default
    private Integer status = 0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.status == null) this.status = 0;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // ---- 状态常量 ----
    public static final int STATUS_PENDING  = 0;  // 待审核
    public static final int STATUS_ON_SALE  = 1;  // 在售
    public static final int STATUS_OFFLINE  = 2;  // 已下架
    public static final int STATUS_REJECTED = 3;  // 已驳回
}
