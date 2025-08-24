package com.ga.ecommercebe.dto.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartEventDto {
    private String eventType; // e.g., ITEM_ADDED, ITEM_REMOVED, CART_CLEARED
    private Long userId;
    private Long cartId;
    private Long cartItemId; // Nullable, relevant for item-specific events
    private Long productId;  // Nullable, relevant for item-specific events
    private Integer quantity;    // Nullable, relevant for item-specific events

    public static CartEventDto itemAdded(Long userId, Long cartId, Long cartItemId, Long productId, Integer quantity) {
        return new CartEventDto("ITEM_ADDED", userId, cartId, cartItemId, productId, quantity);
    }

    public static CartEventDto itemUpdated(Long userId, Long cartId, Long cartItemId, Long productId, Integer quantity) {
        return new CartEventDto("ITEM_UPDATED", userId, cartId, cartItemId, productId, quantity);
    }

    public static CartEventDto itemRemoved(Long userId, Long cartId, Long cartItemId, Long productId) {
        return new CartEventDto("ITEM_REMOVED", userId, cartId, cartItemId, productId, null);
    }

    public static CartEventDto cartCleared(Long userId, Long cartId) {
        return new CartEventDto("CART_CLEARED", userId, cartId, null, null, null);
    }
}
