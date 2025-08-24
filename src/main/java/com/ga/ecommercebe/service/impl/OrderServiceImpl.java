package com.ga.ecommercebe.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ga.ecommercebe.dto.event.PaymentEventDto;
import com.ga.ecommercebe.dto.order.CheckoutRequestDto;
import com.ga.ecommercebe.dto.order.OrderResponseDto;
import com.ga.ecommercebe.dto.user.SendEmailDto;
import com.ga.ecommercebe.model.*;
import com.ga.ecommercebe.repository.CartRepository;
import com.ga.ecommercebe.repository.OrderRepository;
import com.ga.ecommercebe.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@Transactional
public class OrderServiceImpl implements OrderService {

    @Value("${kafka.topic.order-created:orderCreated}")
    private String orderCreatedTopic;

    @Value("${kafka.topic.payment-events:payment-events}")
    private String paymentEventsTopic;
    
    @Value("${kafka.topic.send-email:sendEmail}")
    private String sendEmailTopic;

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    
    public OrderServiceImpl(OrderRepository orderRepository,
                           CartRepository cartRepository,
                           KafkaTemplate<String, String> kafkaTemplate,
                           ObjectMapper objectMapper) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }
    
    @Override
    public OrderResponseDto checkout(User user, CheckoutRequestDto request) {
        log.info("Processing checkout for user {}", user.getId());
        
        Optional<Cart> cartOpt = cartRepository.findByUserAndStatus(user, Cart.CartStatus.ACTIVE);
        if (cartOpt.isEmpty() || cartOpt.get().getCartItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }
        
        Cart cart = cartOpt.get();
        
        Order order = new Order();
        order.setUser(user);
        order.setDeliveryAddress(request.getDeliveryAddress());
        order.setPaymentMethod(request.getPaymentMethod()); // This is the selected method string
        order.setStatus(Order.OrderStatus.PENDING); // Initial status
        order.setTrackingNumber(generateTrackingNumber());
        
        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cart.getCartItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(cartItem.getUnitPrice());
            orderItem.calculateTotalPrice(); // Explicitly calculate total price
            orderItems.add(orderItem);
        }
        
        order.setOrderItems(orderItems);
        order.calculateTotalAmount();
        
        Order savedOrder = orderRepository.save(order);
        
        cart.setStatus(Cart.CartStatus.CHECKED_OUT);
        cartRepository.save(cart);
        
        sendOrderConfirmationEmail(user, savedOrder);
        publishOrderCreatedEvent(savedOrder);
        
        log.info("Order created successfully with id: {}", savedOrder.getId());
        return OrderResponseDto.from(savedOrder);
    }
    
    @Override
    public OrderResponseDto getOrder(Long orderId) {
        log.info("Getting order with id: {}", orderId);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));
        return OrderResponseDto.from(order);
    }
    
    @Override
    public Page<OrderResponseDto> getOrderHistory(User user, Pageable pageable) {
        log.info("Getting order history for user {}", user.getId());
        Page<Order> orders = orderRepository.findByUserOrderByCreatedAtDesc(user, pageable);
        return orders.map(OrderResponseDto::from);
    }
    
    @Override
    public OrderResponseDto updateOrderStatus(Long orderId, Order.OrderStatus status) {
        log.info("Updating order {} status to {}", orderId, status);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));
        
        Order.OrderStatus oldStatus = order.getStatus();
        order.setStatus(status);
        Order savedOrder = orderRepository.save(order);
        
        sendOrderStatusUpdateEmail(order.getUser(), savedOrder);

        // If status changed to CONFIRMED, publish a simulated payment confirmation event
        if (status == Order.OrderStatus.CONFIRMED && oldStatus != Order.OrderStatus.CONFIRMED) {
            publishPaymentConfirmedEvent(savedOrder);
        }
        
        return OrderResponseDto.from(savedOrder);
    }
    
    @Override
    public OrderResponseDto trackOrder(String trackingNumber) {
        log.info("Tracking order with tracking number: {}", trackingNumber);
        Order order = orderRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new RuntimeException("Order not found with tracking number: " + trackingNumber));
        return OrderResponseDto.from(order);
    }
    
    private String generateTrackingNumber() {
        return "TRK" + RandomStringUtils.randomAlphanumeric(10).toUpperCase();
    }
    
    private void sendOrderConfirmationEmail(User user, Order order) {
        try {
            SendEmailDto emailDto = new SendEmailDto();
            emailDto.setEmail(user.getEmail());
            emailDto.setSubject("Order Confirmation - Order #" + order.getId());
            emailDto.setBody("Your order has been confirmed. Tracking Number: " + order.getTrackingNumber());
            
            kafkaTemplate.send(sendEmailTopic, objectMapper.writeValueAsString(emailDto));
            log.info("Sent order confirmation email event for order {}", order.getId());
        } catch (Exception e) {
            log.error("Failed to send order confirmation email event for order {}", order.getId(), e);
        }
    }
    
    private void sendOrderStatusUpdateEmail(User user, Order order) {
        try {
            SendEmailDto emailDto = new SendEmailDto();
            emailDto.setEmail(user.getEmail());
            emailDto.setSubject("Order Status Update - Order #" + order.getId());
            emailDto.setBody("Your order status has been updated to: " + order.getStatus());
            
            kafkaTemplate.send(sendEmailTopic, objectMapper.writeValueAsString(emailDto));
            log.info("Sent order status update email event for order {}", order.getId());
        } catch (Exception e) {
            log.error("Failed to send order status update email event for order {}", order.getId(), e);
        }
    }
    
    private void publishOrderCreatedEvent(Order order) {
        try {
            String orderEventPayload = objectMapper.writeValueAsString(OrderResponseDto.from(order)); // Send richer DTO
            kafkaTemplate.send(orderCreatedTopic, order.getId().toString(), orderEventPayload);
            log.info("Published order created event to Kafka topic {} for order {}", orderCreatedTopic, order.getId());
        } catch (Exception e) {
            log.error("Failed to publish order created event for order {}", order.getId(), e);
        }
    }

    private void publishPaymentConfirmedEvent(Order order) {
        try {
            PaymentEventDto paymentEvent = new PaymentEventDto(
                    "PAYMENT_CONFIRMED",
                    order.getId(),
                    order.getPaymentTransactionId(), // This would be set by actual payment gateway callback
                    "Payment for order " + order.getId() + " confirmed."
            );
            String paymentEventPayload = objectMapper.writeValueAsString(paymentEvent);
            kafkaTemplate.send(paymentEventsTopic, order.getId().toString(), paymentEventPayload);
            log.info("Published payment confirmed event to Kafka topic {} for order {}", paymentEventsTopic, order.getId());
        } catch (Exception e) {
            log.error("Failed to publish payment confirmed event for order {}", order.getId(), e);
        }
    }
}
