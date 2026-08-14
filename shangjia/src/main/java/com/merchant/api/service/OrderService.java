package com.merchant.api.service;

import com.merchant.api.dto.LogisticsResponse;
import com.merchant.api.dto.OrderResponse;
import com.merchant.api.dto.PageResult;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单管理服务接口
 */
public interface OrderService {

    /** 商家端订单列表（分页+筛选） */
    PageResult<OrderResponse> listMerchantOrders(Integer status, LocalDateTime startTime, LocalDateTime endTime,
                                                  int page, int size);

    /** 待发货订单计数（红点提示） */
    long getUnprocessedCount();

    /** 发货操作 */
    void shipOrder(Long orderId, String shipNo);

    /** 查询物流轨迹 */
    List<LogisticsResponse> getLogistics(Long orderId);
}
