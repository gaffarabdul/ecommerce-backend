package com.ga.ecommercebe.service;

import com.ga.ecommercebe.dto.order.CheckoutRequestDto;
import com.ga.ecommercebe.dto.order.OrderResponseDto;
import com.ga.ecommercebe.model.Order;
import com.ga.ecommercebe.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderService {
    OrderResponseDto checkout(User user, CheckoutRequestDto request);
    OrderResponseDto getOrder(Long orderId);
    Page<OrderResponseDto> getOrderHistory(User user, Pageable pageable);
    OrderResponseDto updateOrderStatus(Long orderId, Order.OrderStatus status);
    OrderResponseDto trackOrder(String trackingNumber);
}
