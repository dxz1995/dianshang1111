package com.merchant.api.repository;

import com.merchant.api.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * 商家端订单列表（多租户隔离）
     * 支持状态筛选和时间范围，待发货优先排序
     */
    @Query("SELECT o FROM Order o WHERE o.merchantId = :merchantId " +
           "AND (:status IS NULL OR o.status = :status) " +
           "AND (:startTime IS NULL OR o.createdAt >= :startTime) " +
           "AND (:endTime IS NULL OR o.createdAt <= :endTime) " +
           "ORDER BY CASE WHEN o.status = 0 THEN 0 ELSE 1 END, o.createdAt DESC")
    Page<Order> findByMerchantWithFilters(
            @Param("merchantId") Long merchantId,
            @Param("status") Integer status,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable);

    /** 查询待发货订单数（商家端红点计数） */
    long countByMerchantIdAndStatus(Long merchantId, Integer status);

    /** 统计商家订单总数 */
    long countByMerchantId(Long merchantId);

    /** 查询待发货且已超时的订单（定时任务用） */
    List<Order> findByStatusAndShipDeadlineBefore(Integer status, LocalDateTime deadline);

    /** 查询订单详情（校验归属） */
    @Query("SELECT o FROM Order o WHERE o.id = :id AND o.merchantId = :merchantId")
    java.util.Optional<Order> findByIdAndMerchantId(@Param("id") Long id, @Param("merchantId") Long merchantId);
}
