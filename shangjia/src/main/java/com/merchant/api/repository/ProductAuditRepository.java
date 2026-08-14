package com.merchant.api.repository;

import com.merchant.api.entity.ProductAudit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductAuditRepository extends JpaRepository<ProductAudit, Long> {

    List<ProductAudit> findByProductIdOrderByCreatedAtDesc(Long productId);
}
