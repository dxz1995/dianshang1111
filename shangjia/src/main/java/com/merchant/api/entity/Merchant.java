package com.merchant.api.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 商家账号实体 —— 多租户体系的核心
 * <p>
 * 所有业务表通过 merchant_id 与该表的 id 关联，实现数据隔离。
 * 商家登录后，JWT 中携带 merchant_id，后续所有查询必须绑定此值。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "merchants")
public class Merchant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 手机号（唯一登录凭证） */
    @Column(nullable = false, unique = true, length = 20)
    private String phone;

    /** BCrypt 密码哈希 */
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    /** 店铺名称 */
    @Column(name = "shop_name", nullable = false, length = 100)
    private String shopName;

    /** 状态：0=禁用，1=正常 */
    @Column(nullable = false)
    @Builder.Default
    private Integer status = 1;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
