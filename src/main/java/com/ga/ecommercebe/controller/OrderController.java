package com.ga.ecommercebe.controller;

import com.ga.ecommercebe.dto.order.CheckoutRequestDto;
import com.ga.ecommercebe.dto.order.OrderResponseDto;
import com.ga.ecommercebe.model.Order;
import com.ga.ecommercebe.model.Token;
import com.ga.ecommercebe.model.User;
import com.ga.ecommercebe.repository.TokenRepository;
import com.ga.ecommercebe.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.Optional;

@RestController
@RequestMapping("/api/orders")
@Slf4j
@Tag(name = "Order", description = "Order management APIs")
public class OrderController {
    
    private final OrderService orderService;
    private final TokenRepository tokenRepository;
    
    public OrderController(OrderService orderService, TokenRepository tokenRepository) {
        this.orderService = orderService;
        this.tokenRepository = tokenRepository;
    }
    
    @Operation(summary = "Checkout cart", description = "Creates an order from the user's current cart")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid checkout request"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access")
    })
    @PostMapping("/checkout")
    public ResponseEntity<OrderResponseDto> checkout(
            @Parameter(description = "Authorization token", required = true)
            @RequestHeader("Authorization") String token,
            @Parameter(description = "Checkout request", required = true)
            @RequestBody CheckoutRequestDto request) {
        
        User user = validateTokenAndGetUser(token);
        log.info("Processing checkout for user {}", user.getId());
        
        OrderResponseDto response = orderService.checkout(user, request);
        return ResponseEntity.ok(response);
    }
    
    @Operation(summary = "Get order by ID", description = "Retrieves a specific order by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Order not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access")
    })
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponseDto> getOrder(
            @Parameter(description = "Authorization token", required = true)
            @RequestHeader("Authorization") String token,
            @Parameter(description = "Order ID", required = true)
            @PathVariable Long orderId) {
        
        validateTokenAndGetUser(token); // Validate token
        log.info("Getting order with id: {}", orderId);
        
        OrderResponseDto response = orderService.getOrder(orderId);
        return ResponseEntity.ok(response);
    }
    
    @Operation(summary = "Get order history", description = "Retrieves the user's order history with pagination")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order history retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access")
    })
    @GetMapping("/history")
    public ResponseEntity<Page<OrderResponseDto>> getOrderHistory(
            @Parameter(description = "Authorization token", required = true)
            @RequestHeader("Authorization") String token,
            @Parameter(description = "Page number (zero-based)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "10") int size) {
        
        User user = validateTokenAndGetUser(token);
        log.info("Getting order history for user {}", user.getId());
        
        Pageable pageable = PageRequest.of(page, size);
        Page<OrderResponseDto> response = orderService.getOrderHistory(user, pageable);
        return ResponseEntity.ok(response);
    }
    
    @Operation(summary = "Track order", description = "Tracks an order using tracking number")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order tracking information retrieved"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    @GetMapping("/track/{trackingNumber}")
    public ResponseEntity<OrderResponseDto> trackOrder(
            @Parameter(description = "Tracking number", required = true)
            @PathVariable String trackingNumber) {
        
        log.info("Tracking order with tracking number: {}", trackingNumber);
        
        OrderResponseDto response = orderService.trackOrder(trackingNumber);
        return ResponseEntity.ok(response);
    }
    
    @Operation(summary = "Update order status", description = "Updates the status of an order (Admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order status updated successfully"),
            @ApiResponse(responseCode = "404", description = "Order not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access"),
            @ApiResponse(responseCode = "403", description = "Forbidden access")
    })
    @PutMapping("/{orderId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OrderResponseDto> updateOrderStatus(
            @Parameter(description = "Authorization token", required = true)
            @RequestHeader("Authorization") String token,
            @Parameter(description = "Order ID", required = true)
            @PathVariable Long orderId,
            @Parameter(description = "New order status", required = true)
            @RequestParam Order.OrderStatus status) {
        
        validateTokenAndGetUser(token); // Still useful for logging/auditing if needed
        log.info("Updating order {} status to {}", orderId, status);
        
        OrderResponseDto response = orderService.updateOrderStatus(orderId, status);
        return ResponseEntity.ok(response);
    }
    
    private User validateTokenAndGetUser(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Invalid authorization header");
        }
        
        String tokenValue = authHeader.substring(7);
        Optional<Token> tokenOpt = tokenRepository.findByValueAndDeletedAndExpiryAtGreaterThan(
                tokenValue, false, new Date());
        
        if (tokenOpt.isEmpty()) {
            throw new RuntimeException("Invalid or expired token");
        }
        
        return tokenOpt.get().getUser();
    }
}
