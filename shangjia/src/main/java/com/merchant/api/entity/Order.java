package com.merchant.api.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体
 * <p>
 * 状态流转：
 *   0(待发货) → 1(已发货) → 2(已签收)
 *   0(待发货) → 4(已自动退款，超时48h未发货)
 *   1(已发货) → 3(已退款，用户申请)
 * 已发货(order.status=1)的订单不可再次发货，也不会被超时退款扫描。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_no", nullable = false, unique = true, length = 32)
    private String orderNo;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    /** 商家ID —— 多租户隔离键 */
    @Column(name = "merchant_id", nullable = false)
    @JsonIgnore
    private Long merchantId;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "address_id")
    @Builder.Default
    private Long addressId = 0L;

    /** 状态：0=待发货，1=已发货，2=已签收，3=已退款，4=已自动退款 */
    @Column(nullable = false)
    @Builder.Default
    private Integer status = 0;

    @Column(name = "ship_no", length = 64)
    private String shipNo;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** 最晚发货时间 = created_at + 48h，超时未发货则自动退款 */
    @Column(name = "ship_deadline", nullable = false)
    private LocalDateTime shipDeadline;

    @Column(name = "shipped_at")
    private LocalDateTime shippedAt;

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

    // ---- 状态常量 ----
    public static final int STATUS_PENDING_SHIP  = 0;  // 待发货
    public static final int STATUS_SHIPPED       = 1;  // 已发货
    public static final int STATUS_RECEIVED      = 2;  // 已签收
    public static final int STATUS_REFUNDED      = 3;  // 已退款
    public static final int STATUS_AUTO_REFUNDED = 4;  // 已自动退款
}
