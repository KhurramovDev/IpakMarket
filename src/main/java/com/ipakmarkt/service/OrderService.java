package com.ipakmarkt.service;

import com.ipakmarkt.dto.OrderPreviewResponse;
import com.ipakmarkt.dto.OrderRequest;
import com.ipakmarkt.entity.Order;

import java.util.UUID;

public interface OrderService {
    OrderPreviewResponse previewOrder(UUID userId);
    Order placeOrder(UUID userId, OrderRequest request);
    void processClickWebhook(String transactionId, String orderNumber, String amount, String status, String signature);
    void processPaymeWebhook(String transactionId, String orderNumber, String amount, String status, String signature);
}
