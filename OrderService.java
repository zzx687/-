package com.md.basePlatform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.md.basePlatform.service.dto.OrderCreateRequest;
import com.md.basePlatform.service.dto.OrderResponse;

public interface OrderService {

    OrderResponse createOrder(Long userId, OrderCreateRequest request);

    IPage<OrderResponse> listUserOrders(Long userId, Page<OrderResponse> page);

    OrderResponse getOrder(Long userId, Long orderId);
}
