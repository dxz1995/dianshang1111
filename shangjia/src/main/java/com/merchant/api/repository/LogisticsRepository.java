package com.merchant.api.repository;

import com.merchant.api.entity.Logistics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LogisticsRepository extends JpaRepository<Logistics, Long> {

    /** 根据订单ID查询完整物流轨迹，按时间排序 */
    List<Logistics> findByOrderIdOrderByOccurredAtAsc(Long orderId);
}
