package com.ga.ecommercebe.dto.order;

import com.ga.ecommercebe.model.Order;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@Setter
public class OrderResponseDto {
    private Long orderId;
    private String status;
    private BigDecimal totalAmount;
    private String deliveryAddress;
    private String paymentMethod;
    private String trackingNumber;
    private Date createdAt;
    private List<OrderItemDto> orderItems;
    
    public static OrderResponseDto from(Order order) {
        OrderResponseDto dto = new OrderResponseDto();
        dto.setOrderId(order.getId());
        dto.setStatus(order.getStatus().toString());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setDeliveryAddress(order.getDeliveryAddress());
        dto.setPaymentMethod(order.getPaymentMethod());
        dto.setTrackingNumber(order.getTrackingNumber());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setOrderItems(order.getOrderItems().stream()
                .map(OrderItemDto::from)
                .collect(Collectors.toList()));
        return dto;
    }
}
