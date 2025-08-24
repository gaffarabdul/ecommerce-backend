package com.ga.ecommercebe.controller;

import com.ga.ecommercebe.dto.cart.AddToCartRequestDto;
import com.ga.ecommercebe.dto.cart.CartResponseDto;
import com.ga.ecommercebe.model.Token;
import com.ga.ecommercebe.model.User;
import com.ga.ecommercebe.repository.TokenRepository;
import com.ga.ecommercebe.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.Optional;

@RestController
@RequestMapping("/api/cart")
@Slf4j
@Tag(name = "Cart", description = "Shopping cart management APIs")
public class CartController {
    
    private final CartService cartService;
    private final TokenRepository tokenRepository;
    
    public CartController(CartService cartService, TokenRepository tokenRepository) {
        this.cartService = cartService;
        this.tokenRepository = tokenRepository;
    }
    
    @Operation(summary = "Add product to cart", description = "Adds a product to the user's shopping cart")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product added to cart successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    @PostMapping("/add")
    public ResponseEntity<CartResponseDto> addToCart(
            @Parameter(description = "Authorization token", required = true)
            @RequestHeader("Authorization") String token,
            @Parameter(description = "Add to cart request", required = true)
            @RequestBody AddToCartRequestDto request) {
        
        User user = validateTokenAndGetUser(token);
        log.info("Adding product {} to cart for user {}", request.getProductId(), user.getId());
        
        CartResponseDto response = cartService.addToCart(user, request);
        return ResponseEntity.ok(response);
    }
    
    @Operation(summary = "Get user's cart", description = "Retrieves the current user's shopping cart")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cart retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access")
    })
    @GetMapping
    public ResponseEntity<CartResponseDto> getCart(
            @Parameter(description = "Authorization token", required = true)
            @RequestHeader("Authorization") String token) {
        
        User user = validateTokenAndGetUser(token);
        log.info("Getting cart for user {}", user.getId());
        
        CartResponseDto response = cartService.getCart(user);
        return ResponseEntity.ok(response);
    }
    
    @Operation(summary = "Update cart item quantity", description = "Updates the quantity of a specific item in the cart")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cart item updated successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access"),
            @ApiResponse(responseCode = "404", description = "Cart item not found")
    })
    @PutMapping("/item/{cartItemId}")
    public ResponseEntity<CartResponseDto> updateCartItem(
            @Parameter(description = "Authorization token", required = true)
            @RequestHeader("Authorization") String token,
            @Parameter(description = "Cart item ID", required = true)
            @PathVariable Long cartItemId,
            @Parameter(description = "New quantity", required = true)
            @RequestParam Integer quantity) {
        
        User user = validateTokenAndGetUser(token);
        log.info("Updating cart item {} quantity to {} for user {}", cartItemId, quantity, user.getId());
        
        CartResponseDto response = cartService.updateCartItem(user, cartItemId, quantity);
        return ResponseEntity.ok(response);
    }
    
    @Operation(summary = "Remove item from cart", description = "Removes a specific item from the cart")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Item removed successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access"),
            @ApiResponse(responseCode = "404", description = "Cart item not found")
    })
    @DeleteMapping("/item/{cartItemId}")
    public ResponseEntity<Void> removeFromCart(
            @Parameter(description = "Authorization token", required = true)
            @RequestHeader("Authorization") String token,
            @Parameter(description = "Cart item ID", required = true)
            @PathVariable Long cartItemId) {
        
        User user = validateTokenAndGetUser(token);
        log.info("Removing cart item {} for user {}", cartItemId, user.getId());
        
        cartService.removeFromCart(user, cartItemId);
        return ResponseEntity.noContent().build();
    }
    
    @Operation(summary = "Clear cart", description = "Removes all items from the user's cart")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Cart cleared successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access")
    })
    @DeleteMapping("/clear")
    public ResponseEntity<Void> clearCart(
            @Parameter(description = "Authorization token", required = true)
            @RequestHeader("Authorization") String token) {
        
        User user = validateTokenAndGetUser(token);
        log.info("Clearing cart for user {}", user.getId());
        
        cartService.clearCart(user);
        return ResponseEntity.noContent().build();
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
