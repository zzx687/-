package com.md.basePlatform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.md.basePlatform.domain.Order;
import com.md.basePlatform.domain.OrderItem;
import com.md.basePlatform.domain.Product;
import com.md.basePlatform.domain.User;
import com.md.basePlatform.domain.enums.OrderStatus;
import com.md.basePlatform.exception.BusinessException;
import com.md.basePlatform.mapper.OrderItemMapper;
import com.md.basePlatform.mapper.OrderMapper;
import com.md.basePlatform.repository.ProductRepository;
import com.md.basePlatform.repository.UserRepository;
import com.md.basePlatform.service.OrderService;
import com.md.basePlatform.service.dto.OrderCreateRequest;
import com.md.basePlatform.service.dto.OrderResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public OrderResponse createOrder(Long userId, OrderCreateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        Order order = new Order();
        order.setOrderNo("ORD" + System.currentTimeMillis());
        order.setUserId(userId);
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());
        orderMapper.insert(order);

        List<OrderItem> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (OrderCreateRequest.OrderItemRequest itemReq : request.getItems()) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new BusinessException("商品不存在: " + itemReq.getProductId()));

            if (product.getStock() < itemReq.getQuantity()) {
                throw new BusinessException("商品 " + product.getName() + " 库存不足");
            }

            product.setStock(product.getStock() - itemReq.getQuantity());
            productRepository.save(product);

            OrderItem item = OrderItem.builder()
                    .orderId(order.getId())
                    .productId(product.getId())
                    .quantity(itemReq.getQuantity())
                    .price(product.getPrice())
                    .build();
            orderItemMapper.insert(item);

            item.setProduct(product);
            items.add(item);

            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity())));
        }

        order.setTotalAmount(total);
        orderMapper.updateById(order);

        order.setUser(user);
        order.setItems(items);
        return OrderResponse.from(order);
    }

    @Override
    public IPage<OrderResponse> listUserOrders(Long userId, Page<OrderResponse> page) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId)
               .orderByDesc(Order::getCreatedAt);

        Page<Order> orderPage = new Page<>(page.getCurrent(), page.getSize());
        IPage<Order> result = orderMapper.selectPage(orderPage, wrapper);

        List<OrderResponse> responses = new ArrayList<>();
        for (Order order : result.getRecords()) {
            List<OrderItem> items = orderItemMapper.selectList(
                    new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
            );
            for (OrderItem item : items) {
                productRepository.findById(item.getProductId())
                        .ifPresent(item::setProduct);
            }
            order.setItems(items);
            userRepository.findById(order.getUserId()).ifPresent(order::setUser);
            responses.add(OrderResponse.from(order));
        }

        Page<OrderResponse> responsePage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        responsePage.setRecords(responses);
        return responsePage;
    }

    @Override
    public OrderResponse getOrder(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权访问该订单");
        }

        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
        );
        for (OrderItem item : items) {
            productRepository.findById(item.getProductId())
                    .ifPresent(item::setProduct);
        }
        order.setItems(items);
        userRepository.findById(order.getUserId()).ifPresent(order::setUser);

        return OrderResponse.from(order);
    }
}
