package com.merchant.api.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 商品审核记录 —— 记录每次审核动作（提交/通过/驳回）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "product_audits")
public class ProductAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    /** 审核管理员ID，0 表示系统自动 */
    @Column(name = "admin_id")
    @Builder.Default
    private Long adminId = 0L;

    /** 操作：SUBMIT / APPROVE / REJECT */
    @Column(nullable = false, length = 20)
    private String action;

    @Column(length = 500)
    private String reason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // 审核动作常量
    public static final String ACTION_SUBMIT  = "SUBMIT";
    public static final String ACTION_APPROVE = "APPROVE";
    public static final String ACTION_REJECT  = "REJECT";
}
