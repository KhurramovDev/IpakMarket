package com.ipakmarkt.controller;

import com.ipakmarkt.dto.OrderPreviewResponse;
import com.ipakmarkt.dto.OrderRequest;
import com.ipakmarkt.entity.Order;
import com.ipakmarkt.security.CustomUserDetails;
import com.ipakmarkt.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/orders/preview")
    public ResponseEntity<OrderPreviewResponse> previewOrder(@AuthenticationPrincipal CustomUserDetails currentUser) {
        if (currentUser == null) {
            return ResponseEntity.status(401).build();
        }
        OrderPreviewResponse preview = orderService.previewOrder(currentUser.getId());
        return ResponseEntity.ok(preview);
    }

    @PostMapping("/orders")
    public ResponseEntity<Order> placeOrder(
            @Valid @RequestBody OrderRequest request,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        if (currentUser == null) {
            return ResponseEntity.status(401).build();
        }
        Order order = orderService.placeOrder(currentUser.getId(), request);
        return ResponseEntity.ok(order);
    }

    @PostMapping("/webhooks/click")
    public ResponseEntity<String> handleClickWebhook(
            @RequestParam String transactionId,
            @RequestParam String orderNumber,
            @RequestParam String amount,
            @RequestParam String status,
            @RequestParam String signature) {
        orderService.processClickWebhook(transactionId, orderNumber, amount, status, signature);
        return ResponseEntity.ok("OK");
    }

    @PostMapping("/webhooks/payme")
    public ResponseEntity<String> handlePaymeWebhook(
            @RequestParam String transactionId,
            @RequestParam String orderNumber,
            @RequestParam String amount,
            @RequestParam String status,
            @RequestParam String signature) {
        orderService.processPaymeWebhook(transactionId, orderNumber, amount, status, signature);
        return ResponseEntity.ok("OK");
    }
}
