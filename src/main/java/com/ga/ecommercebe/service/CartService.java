package com.ga.ecommercebe.service;

import com.ga.ecommercebe.dto.cart.AddToCartRequestDto;
import com.ga.ecommercebe.dto.cart.CartResponseDto;
import com.ga.ecommercebe.model.User;

public interface CartService {
    CartResponseDto addToCart(User user, AddToCartRequestDto request);
    CartResponseDto getCart(User user);
    CartResponseDto updateCartItem(User user, Long cartItemId, Integer quantity);
    CartResponseDto removeFromCart(User user, Long cartItemId);
    void clearCart(User user);
}
