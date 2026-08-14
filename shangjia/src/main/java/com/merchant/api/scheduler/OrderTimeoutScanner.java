package com.merchant.api.scheduler;

import com.merchant.api.entity.Order;
import com.merchant.api.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 超时自动退款定时任务
 * <p>
 * 每分钟扫描 orders 表中 status=待发货(0) 且 ship_deadline < NOW() 的订单，
 * 将其状态更新为"已自动退款"(4)。
 * <p>
 * 分布式锁设计（Redis SETNX）：
 * - 锁 key：lock:order-timeout-refund
 * - 锁 TTL：50 秒（小于执行间隔 60 秒，防止死锁）
 * - SETNX 保证只有一个实例执行，确保幂等性。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderTimeoutScanner {

    private final OrderRepository orderRepository;
    private final StringRedisTemplate stringRedisTemplate;

    private static final String LOCK_KEY = "lock:order-timeout-refund";
    private static final long LOCK_TTL_SECONDS = 50;

    /**
     * 每分钟执行一次超时订单扫描
     * Redis 不可用时降级为无锁模式（单机环境安全）
     */
    @Scheduled(fixedRate = 60000)
    public void scanTimeoutOrders() {
        boolean locked = false;
        try {
            // 尝试获取分布式锁（Redis 可用时）
            Boolean acquired = stringRedisTemplate.opsForValue()
                    .setIfAbsent(LOCK_KEY, "1", Duration.ofSeconds(LOCK_TTL_SECONDS));
            locked = Boolean.TRUE.equals(acquired);
        } catch (Exception e) {
            log.warn("Redis 不可用，降级为无锁模式执行: {}", e.getMessage());
            locked = true; // Redis 不可用时直接执行（单机环境安全）
        }

        if (locked) {
            try {
                log.debug("开始扫描超时订单...");
                doScan();
            } catch (Exception e) {
                log.error("超时订单扫描异常", e);
            } finally {
                try {
                    stringRedisTemplate.delete(LOCK_KEY);
                } catch (Exception ignored) {
                    // Redis 不可用时忽略
                }
            }
        }
    }

    @Transactional
    public void doScan() {
        LocalDateTime now = LocalDateTime.now();
        List<Order> timeoutOrders = orderRepository.findByStatusAndShipDeadlineBefore(
                Order.STATUS_PENDING_SHIP, now);

        if (timeoutOrders.isEmpty()) return;

        log.info("发现 {} 个超时未发货订单，开始自动退款", timeoutOrders.size());

        for (Order order : timeoutOrders) {
            order.setStatus(Order.STATUS_AUTO_REFUNDED);
            orderRepository.save(order);

            log.info("订单自动退款: orderId={}, orderNo={}, merchantId={}, deadline={}",
                    order.getId(), order.getOrderNo(), order.getMerchantId(), order.getShipDeadline());

            // TODO: 触发退款通知（异步）—— 通知商家和用户
            // notificationService.notifyRefund(order.getMerchantId(), order.getUserId(), order.getOrderNo());
        }
    }
}
