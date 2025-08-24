package com.ga.ecommercebe.dto.cart;

import com.ga.ecommercebe.model.Cart;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@Setter
public class CartResponseDto {
    private Long cartId;
    private List<CartItemDto> items;
    private BigDecimal totalAmount;
    private Integer totalItems;
    
    public static CartResponseDto from(Cart cart) {
        CartResponseDto dto = new CartResponseDto();
        dto.setCartId(cart.getId());
        dto.setTotalAmount(cart.getTotalAmount());
        dto.setItems(cart.getCartItems().stream()
                .map(CartItemDto::from)
                .collect(Collectors.toList()));
        dto.setTotalItems(cart.getCartItems().size());
        return dto;
    }
}
