package com.merchant.api.service.impl;

import com.merchant.api.common.BizException;
import com.merchant.api.context.MerchantContext;
import com.merchant.api.dto.LogisticsResponse;
import com.merchant.api.dto.OrderResponse;
import com.merchant.api.dto.PageResult;
import com.merchant.api.entity.Logistics;
import com.merchant.api.entity.Order;
import com.merchant.api.repository.LogisticsRepository;
import com.merchant.api.repository.OrderRepository;
import com.merchant.api.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 订单管理服务实现
 * <p>
 * 关键设计说明：
 * <p>
 * 1. 【多租户隔离】所有查询必须带 merchant_id，发货前校验订单归属。
 * <p>
 * 2. 【状态机保护】发货操作要求 status=待发货(0)，
 *    已发货/已退款/已签收的订单不可再次发货。
 * <p>
 * 3. 【事务】发货操作涉及订单状态更新+物流轨迹插入，使用 @Transactional 确保原子性。
 * <p>
 * 4. 【通知】物流轨迹插入后触发用户通知（当前为模拟，预留扩展点）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final LogisticsRepository logisticsRepository;

    @Override
    public PageResult<OrderResponse> listMerchantOrders(Integer status,
                                                         LocalDateTime startTime,
                                                         LocalDateTime endTime,
                                                         int page, int size) {
        Long merchantId = getCurrentMerchantId();

        // 待发货优先排序已在 JPQL 中处理
        PageRequest pageRequest = PageRequest.of(page, size);
        Page<Order> orderPage = orderRepository.findByMerchantWithFilters(
                merchantId, status, startTime, endTime, pageRequest);

        List<OrderResponse> records = orderPage.getContent().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return PageResult.of(orderPage, records);
    }

    @Override
    public long getUnprocessedCount() {
        Long merchantId = getCurrentMerchantId();
        return orderRepository.countByMerchantIdAndStatus(merchantId, Order.STATUS_PENDING_SHIP);
    }

    @Override
    @Transactional
    public void shipOrder(Long orderId, String shipNo) {
        Long merchantId = getCurrentMerchantId();

        // 校验订单归属（多租户隔离 + 存在性）
        Order order = orderRepository.findByIdAndMerchantId(orderId, merchantId)
                .orElseThrow(() -> BizException.notFound("订单不存在或无权操作"));

        // 状态校验：只有"待发货"的订单才能发货
        if (order.getStatus() != Order.STATUS_PENDING_SHIP) {
            throw BizException.badRequest("只有[待发货]状态的订单才能发货，当前状态："
                    + OrderResponse.statusToText(order.getStatus()));
        }

        // 更新订单状态
        order.setStatus(Order.STATUS_SHIPPED);
        order.setShipNo(shipNo);
        order.setShippedAt(LocalDateTime.now());
        orderRepository.save(order);

        // 插入初始物流轨迹（模拟：已揽件）
        Logistics logistics = Logistics.builder()
                .orderId(orderId)
                .status("已揽件")
                .location("商家仓库")
                .detail("物流单号: " + shipNo + "，快递员已揽收")
                .occurredAt(LocalDateTime.now())
                .build();
        logisticsRepository.save(logistics);

        log.info("商家[{}]发货: orderId={}, shipNo={}", merchantId, orderId, shipNo);

        // TODO: 触发用户通知（异步消息队列/WebSocket）
        // notificationService.notifyUser(order.getUserId(), "您的订单已发货，物流单号：" + shipNo);
    }

    @Override
    public List<LogisticsResponse> getLogistics(Long orderId) {
        Long merchantId = getCurrentMerchantId();

        // 先校验订单归属
        orderRepository.findByIdAndMerchantId(orderId, merchantId)
                .orElseThrow(() -> BizException.notFound("订单不存在或无权查看"));

        List<Logistics> logisticsList = logisticsRepository.findByOrderIdOrderByOccurredAtAsc(orderId);

        return logisticsList.stream()
                .map(l -> LogisticsResponse.builder()
                        .id(l.getId())
                        .status(l.getStatus())
                        .location(l.getLocation())
                        .detail(l.getDetail())
                        .occurredAt(l.getOccurredAt())
                        .build())
                .collect(Collectors.toList());
    }

    private OrderResponse toResponse(Order o) {
        return OrderResponse.builder()
                .id(o.getId())
                .orderNo(o.getOrderNo())
                .userId(o.getUserId())
                .productId(o.getProductId())
                .amount(o.getAmount())
                .status(o.getStatus())
                .statusText(OrderResponse.statusToText(o.getStatus()))
                .shipNo(o.getShipNo())
                .createdAt(o.getCreatedAt())
                .shipDeadline(o.getShipDeadline())
                .shippedAt(o.getShippedAt())
                .build();
    }

    private Long getCurrentMerchantId() {
        Long id = MerchantContext.getMerchantId();
        if (id == null) throw BizException.forbidden("未登录或令牌已失效");
        return id;
    }
}
