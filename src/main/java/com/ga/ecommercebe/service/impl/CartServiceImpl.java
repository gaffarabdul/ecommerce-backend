package com.ga.ecommercebe.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ga.ecommercebe.dto.cart.AddToCartRequestDto;
import com.ga.ecommercebe.dto.cart.CartResponseDto;
import com.ga.ecommercebe.dto.event.CartEventDto;
import com.ga.ecommercebe.model.*;
import com.ga.ecommercebe.repository.CartItemRepository;
import com.ga.ecommercebe.repository.CartRepository;
import com.ga.ecommercebe.repository.ProductRepository;
import com.ga.ecommercebe.service.CartService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@Slf4j
@Transactional
public class CartServiceImpl implements CartService {
    
    @Value("${kafka.topic.cart-events:cart-events}") // Default topic name, can be configured
    private String cartEventsTopic;

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public CartServiceImpl(CartRepository cartRepository,
                          CartItemRepository cartItemRepository,
                          ProductRepository productRepository,
                          KafkaTemplate<String, String> kafkaTemplate,
                          ObjectMapper objectMapper) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }
    
    @Override
    // @CachePut(value = CARTS_CACHE_NAME, key = "#user.id")
    public CartResponseDto addToCart(User user, AddToCartRequestDto request) {
        log.info("Adding product {} to cart for user {} (cache update)", request.getProductId(), user.getId());
        
        Cart cart = getOrCreateActiveCart(user);
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + request.getProductId()));
        
        CartItem cartItem;
        Optional<CartItem> existingCartItemOpt = cartItemRepository.findByCartIdAndProductId(cart.getId(), product.getId());
        
        if (existingCartItemOpt.isPresent()) {
            cartItem = existingCartItemOpt.get();
            cartItem.setQuantity(cartItem.getQuantity() + request.getQuantity());
        } else {
            cartItem = new CartItem();
            cartItem.setCart(cart);
            cartItem.setProduct(product);
            cartItem.setQuantity(request.getQuantity());
            cartItem.setUnitPrice(BigDecimal.valueOf(product.getPrice()));
            cart.getCartItems().add(cartItem); // Ensure the cart object in memory is updated before save
        }
        cartItem = cartItemRepository.save(cartItem); // Save/update cart item
        
        cart.calculateTotalAmount();
        cart = cartRepository.save(cart); // Save cart to update version or timestamps if any

        publishCartEvent(CartEventDto.itemAdded(user.getId(), cart.getId(), cartItem.getId(), product.getId(), cartItem.getQuantity()));
        log.info("Product added to cart successfully for user {}", user.getId());
        return CartResponseDto.from(cart);
    }
    
    @Override
    // @Cacheable(value = CARTS_CACHE_NAME, key = "#user.id")
    public CartResponseDto getCart(User user) {
        log.info("Getting cart for user {} (cacheable)", user.getId());
        Cart cart = getOrCreateActiveCart(user);
        return CartResponseDto.from(cart);
    }
    
    @Override
    // @CachePut(value = CARTS_CACHE_NAME, key = "#user.id")
    public CartResponseDto updateCartItem(User user, Long cartItemId, Integer quantity) {
        log.info("Updating cart item {} for user {} (cache update)", cartItemId, user.getId());
        
        Cart cart = getOrCreateActiveCart(user);
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));
        
        if (!cartItem.getCart().getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Cart item does not belong to user's cart");
        }
        
        if (quantity <= 0) {
            cart.getCartItems().removeIf(ci -> ci.getId().equals(cartItemId)); // Remove from collection by ID
            cartItemRepository.delete(cartItem);
            publishCartEvent(CartEventDto.itemRemoved(user.getId(), cart.getId(), cartItemId, cartItem.getProduct().getId()));
        } else {
            cartItem.setQuantity(quantity);
            cartItemRepository.save(cartItem);
            publishCartEvent(CartEventDto.itemUpdated(user.getId(), cart.getId(), cartItemId, cartItem.getProduct().getId(), quantity));
        }
        
        cart.calculateTotalAmount();
        cart = cartRepository.save(cart);
        
        return CartResponseDto.from(cart);
    }
    
    @Override
    // @CachePut(value = CARTS_CACHE_NAME, key = "#user.id")
    public CartResponseDto removeFromCart(User user, Long cartItemId) {
        log.info("Removing cart item {} for user {} (cache update)", cartItemId, user.getId());
        
        Cart cart = getOrCreateActiveCart(user);
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));
        
        if (!cartItem.getCart().getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Cart item does not belong to user's cart");
        }
        
        Long productId = cartItem.getProduct().getId(); // Get product ID before deleting
        cart.getCartItems().removeIf(ci -> ci.getId().equals(cartItemId));
        cartItemRepository.delete(cartItem);
        cart.calculateTotalAmount();
        cart = cartRepository.save(cart);

        publishCartEvent(CartEventDto.itemRemoved(user.getId(), cart.getId(), cartItemId, productId));
        return CartResponseDto.from(cart);
    }
    
    @Override
    // @CacheEvict(value = CARTS_CACHE_NAME, key = "#user.id")
    public void clearCart(User user) {
        log.info("Clearing cart for user {} (cache evict)", user.getId());
        
        Optional<Cart> cartOpt = cartRepository.findByUserAndStatus(user, Cart.CartStatus.ACTIVE);
        if (cartOpt.isPresent()) {
            Cart cart = cartOpt.get();
            cartItemRepository.deleteAll(cart.getCartItems()); // Delete all items explicitly
            cart.getCartItems().clear();
            cart.setTotalAmount(BigDecimal.ZERO);
            cartRepository.save(cart);
            publishCartEvent(CartEventDto.cartCleared(user.getId(), cart.getId()));
        }
    }
    
    private Cart getOrCreateActiveCart(User user) {
        // First try to find an active cart
        Optional<Cart> activeCartOpt = cartRepository.findByUserAndStatus(user, Cart.CartStatus.ACTIVE);
        if (activeCartOpt.isPresent()) {
            return activeCartOpt.get();
        }
        
        // If no active cart, check if user has any cart (might be CHECKED_OUT)
        Optional<Cart> existingCartOpt = cartRepository.findByUserId(user.getId());
        if (existingCartOpt.isPresent()) {
            // Reset existing cart to ACTIVE and clear items
            Cart existingCart = existingCartOpt.get();
            log.info("Found existing cart for user {}, resetting to ACTIVE status", user.getId());
            
            // Clear all cart items
            cartItemRepository.deleteAll(existingCart.getCartItems());
            existingCart.getCartItems().clear();
            existingCart.setStatus(Cart.CartStatus.ACTIVE);
            existingCart.setTotalAmount(BigDecimal.ZERO);
            
            return cartRepository.save(existingCart);
        }
        
        // If no cart exists at all, create a new one
        log.info("No cart found for user {}, creating a new one.", user.getId());
        Cart newCart = new Cart();
        newCart.setUser(user);
        newCart.setStatus(Cart.CartStatus.ACTIVE);
        return cartRepository.save(newCart);
    }

    private void publishCartEvent(CartEventDto event) {
        try {
            String eventPayload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(cartEventsTopic, event.getCartId().toString(), eventPayload); // Use cartId as key for partitioning
            log.info("Published cart event to Kafka topic {}: {}", cartEventsTopic, eventPayload);
        } catch (JsonProcessingException e) {
            log.error("Error serializing CartEventDto to JSON for Kafka: {}", e.getMessage(), e);
        } catch (Exception e) {
            log.error("Error publishing cart event to Kafka topic {}: {}", cartEventsTopic, e.getMessage(), e);
        }
    }
}
