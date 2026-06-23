package com.ipakmarkt.controller;

import com.ipakmarkt.dto.AddToCartRequest;
import com.ipakmarkt.dto.CartDto;
import com.ipakmarkt.security.CustomUserDetails;
import com.ipakmarkt.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    private UUID getUserId(CustomUserDetails currentUser) {
        return currentUser != null ? currentUser.getId() : null;
    }

    @GetMapping
    public ResponseEntity<CartDto> getCart(
            @RequestHeader(value = "X-Session-ID", required = false) String sessionId,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        UUID userId = getUserId(currentUser);
        CartDto cart = cartService.getCartSummary(userId, sessionId);
        return ResponseEntity.ok(cart);
    }

    @PostMapping("/items")
    public ResponseEntity<CartDto> addToCart(
            @Valid @RequestBody AddToCartRequest request,
            @RequestHeader(value = "X-Session-ID", required = false) String sessionId,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        UUID userId = getUserId(currentUser);
        CartDto cart = cartService.addToCart(userId, sessionId, request.getProductId(), request.getVariantId(), request.getQuantity());
        return ResponseEntity.ok(cart);
    }

    @PatchMapping("/items/{id}")
    public ResponseEntity<CartDto> updateQuantity(
            @PathVariable("id") Long cartItemId,
            @RequestParam int quantity,
            @RequestHeader(value = "X-Session-ID", required = false) String sessionId,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        UUID userId = getUserId(currentUser);
        CartDto cart = cartService.updateQuantity(userId, sessionId, cartItemId, quantity);
        return ResponseEntity.ok(cart);
    }

    @DeleteMapping("/items/{id}")
    public ResponseEntity<CartDto> removeFromCart(
            @PathVariable("id") Long cartItemId,
            @RequestHeader(value = "X-Session-ID", required = false) String sessionId,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        UUID userId = getUserId(currentUser);
        CartDto cart = cartService.removeFromCart(userId, sessionId, cartItemId);
        return ResponseEntity.ok(cart);
    }

    @PostMapping("/merge")
    public ResponseEntity<String> mergeCart(
            @RequestHeader(value = "X-Session-ID") String sessionId,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        if (currentUser == null) {
            return ResponseEntity.status(401).body("User must be logged in to merge cart");
        }
        cartService.mergeCart(currentUser.getId(), sessionId);
        return ResponseEntity.ok("Cart merged successfully");
    }
}
