package com.ipakmarkt.service;

import com.ipakmarkt.dto.CartDto;
import java.util.UUID;

public interface CartService {
    CartDto getCartSummary(UUID userId, String sessionId);
    CartDto addToCart(UUID userId, String sessionId, Long productId, Long variantId, int quantity);
    CartDto updateQuantity(UUID userId, String sessionId, Long cartItemId, int quantity);
    CartDto removeFromCart(UUID userId, String sessionId, Long cartItemId);
    void mergeCart(UUID userId, String sessionId);
}
