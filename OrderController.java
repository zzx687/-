package com.md.basePlatform.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.md.basePlatform.common.ApiResponse;
import com.md.basePlatform.common.PageResult;
import com.md.basePlatform.service.OrderService;
import com.md.basePlatform.service.dto.OrderCreateRequest;
import com.md.basePlatform.service.dto.OrderResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "订单接口")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @Operation(summary = "创建订单")
    public ApiResponse<OrderResponse> createOrder(
            @Valid @RequestBody OrderCreateRequest request,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        OrderResponse response = orderService.createOrder(userId, request);
        return ApiResponse.success("订单创建成功", response);
    }

    @GetMapping
    @Operation(summary = "用户订单列表")
    public ApiResponse<PageResult<OrderResponse>> listOrders(
            Authentication authentication,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {
        Long userId = (Long) authentication.getPrincipal();
        IPage<OrderResponse> result = orderService.listUserOrders(userId, new Page<>(page + 1, size));
        return ApiResponse.success(PageResult.of(result));
    }

    @GetMapping("/{id}")
    @Operation(summary = "订单详情")
    public ApiResponse<OrderResponse> getOrder(@PathVariable Long id,
                                               Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        OrderResponse response = orderService.getOrder(userId, id);
        return ApiResponse.success(response);
    }
}
