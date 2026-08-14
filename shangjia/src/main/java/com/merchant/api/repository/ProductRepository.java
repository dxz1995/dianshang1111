package com.merchant.api.repository;

import com.merchant.api.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * 商家端商品列表（多租户隔离：必须带 merchant_id）
     * 支持状态筛选和名称模糊搜索
     */
    @Query("SELECT p FROM Product p WHERE p.merchantId = :merchantId " +
           "AND (:status IS NULL OR p.status = :status) " +
           "AND (:keyword IS NULL OR p.name LIKE %:keyword%)")
    Page<Product> findByMerchantWithFilters(
            @Param("merchantId") Long merchantId,
            @Param("status") Integer status,
            @Param("keyword") String keyword,
            Pageable pageable);

    /** 查询商品详情（同时校验归属） */
    Optional<Product> findByIdAndMerchantId(Long id, Long merchantId);

    /** 统计某状态下商品数 */
    long countByMerchantIdAndStatus(Long merchantId, Integer status);

    /** 统计商家商品总数 */
    long countByMerchantId(Long merchantId);
}
