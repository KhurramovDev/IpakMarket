package com.ipakmarkt.service.impl;

import com.ipakmarkt.entity.*;
import com.ipakmarkt.repository.*;
import com.ipakmarkt.service.ProfileService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class ProfileServiceImpl implements ProfileService {

    private final OrderRepository orderRepository;
    private final BonusWalletRepository bonusWalletRepository;
    private final BonusTransactionRepository bonusTransactionRepository;
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public ProfileServiceImpl(
            OrderRepository orderRepository,
            BonusWalletRepository bonusWalletRepository,
            BonusTransactionRepository bonusTransactionRepository,
            NotificationRepository notificationRepository,
            UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.bonusWalletRepository = bonusWalletRepository;
        this.bonusTransactionRepository = bonusTransactionRepository;
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Override
    public List<Order> getMyOrders(UUID userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    public Order getOrderById(UUID userId, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with id: " + orderId));
        if (!order.getUser().getId().equals(userId)) {
            throw new SecurityException("You do not have access to this order");
        }
        return order;
    }

    @Override
    public BonusWallet getWallet(UUID userId) {
        return bonusWalletRepository.findByUserId(userId).orElseGet(() -> {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));
            BonusWallet wallet = BonusWallet.builder()
                    .user(user)
                    .balance(BigDecimal.ZERO)
                    .build();
            return bonusWalletRepository.save(wallet);
        });
    }

    @Override
    public List<BonusTransaction> getWalletTransactions(UUID userId) {
        BonusWallet wallet = getWallet(userId);
        return bonusTransactionRepository.findByWalletIdOrderByCreatedAtDesc(wallet.getId());
    }

    @Override
    public List<Notification> getNotifications(UUID userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    @Transactional
    public void markNotificationsRead(UUID userId) {
        List<Notification> unread = notificationRepository
                .findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);
        for (Notification n : unread) {
            n.setRead(true);
        }
        notificationRepository.saveAll(unread);
    }
}
