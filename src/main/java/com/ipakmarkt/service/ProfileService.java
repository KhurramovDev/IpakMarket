package com.ipakmarkt.service;

import com.ipakmarkt.entity.BonusTransaction;
import com.ipakmarkt.entity.BonusWallet;
import com.ipakmarkt.entity.Notification;
import com.ipakmarkt.entity.Order;

import java.util.List;
import java.util.UUID;

public interface ProfileService {
    List<Order> getMyOrders(UUID userId);
    Order getOrderById(UUID userId, Long orderId);
    BonusWallet getWallet(UUID userId);
    List<BonusTransaction> getWalletTransactions(UUID userId);
    List<Notification> getNotifications(UUID userId);
    void markNotificationsRead(UUID userId);
}
