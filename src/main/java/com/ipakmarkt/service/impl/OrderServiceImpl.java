package com.ipakmarkt.service.impl;

import com.ipakmarkt.dto.OrderPreviewResponse;
import com.ipakmarkt.dto.OrderRequest;
import com.ipakmarkt.entity.*;
import com.ipakmarkt.repository.*;
import com.ipakmarkt.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
public class OrderServiceImpl implements OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderServiceImpl.class);

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final PickupPointRepository pickupPointRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final InstallmentPlanRepository installmentPlanRepository;
    private final PaymentRepository paymentRepository;
    private final NotificationRepository notificationRepository;

    public OrderServiceImpl(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            UserRepository userRepository,
            AddressRepository addressRepository,
            PickupPointRepository pickupPointRepository,
            ProductRepository productRepository,
            ProductVariantRepository productVariantRepository,
            InstallmentPlanRepository installmentPlanRepository,
            PaymentRepository paymentRepository,
            NotificationRepository notificationRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
        this.pickupPointRepository = pickupPointRepository;
        this.productRepository = productRepository;
        this.productVariantRepository = productVariantRepository;
        this.installmentPlanRepository = installmentPlanRepository;
        this.paymentRepository = paymentRepository;
        this.notificationRepository = notificationRepository;
    }

    private BigDecimal calculateDeliveryCost(BigDecimal cartFinalAmount) {
        BigDecimal threshold = new BigDecimal("200000");
        if (cartFinalAmount.compareTo(threshold) >= 0) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal("20000");
    }

    @Override
    public OrderPreviewResponse previewOrder(UUID userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found"));

        List<CartItem> items = cartItemRepository.findByCartId(cart.getId());
        if (items.isEmpty()) {
            OrderPreviewResponse preview = new OrderPreviewResponse();
            preview.setTotalAmount(BigDecimal.ZERO);
            preview.setDiscountAmount(BigDecimal.ZERO);
            preview.setDeliveryCost(BigDecimal.ZERO);
            preview.setFinalAmount(BigDecimal.ZERO);
            return preview;
        }

        BigDecimal total = BigDecimal.ZERO;
        BigDecimal finalAmount = BigDecimal.ZERO;

        for (CartItem item : items) {
            BigDecimal price = item.getPriceSnapshot();
            BigDecimal qty = BigDecimal.valueOf(item.getQuantity());
            
            BigDecimal oldPrice = item.getProduct().getPrice();
            if (item.getProduct().getOldPrice() != null) {
                oldPrice = item.getProduct().getOldPrice();
            }
            if (item.getVariant() != null) {
                oldPrice = oldPrice.add(item.getVariant().getPriceDiff());
            }

            total = total.add(oldPrice.multiply(qty));
            finalAmount = finalAmount.add(price.multiply(qty));
        }

        BigDecimal deliveryCost = calculateDeliveryCost(finalAmount);
        BigDecimal netFinalAmount = finalAmount.add(deliveryCost);

        OrderPreviewResponse response = new OrderPreviewResponse();
        response.setTotalAmount(total);
        response.setDiscountAmount(total.subtract(finalAmount));
        response.setDeliveryCost(deliveryCost);
        response.setFinalAmount(netFinalAmount);

        return response;
    }

    @Override
    @Transactional
    public Order placeOrder(UUID userId, OrderRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found"));

        List<CartItem> cartItems = cartItemRepository.findByCartId(cart.getId());
        if (cartItems.isEmpty()) {
            throw new IllegalStateException("Cart is empty");
        }

        BigDecimal cartTotal = BigDecimal.ZERO;
        BigDecimal cartFinal = BigDecimal.ZERO;
        for (CartItem item : cartItems) {
            BigDecimal price = item.getPriceSnapshot();
            BigDecimal qty = BigDecimal.valueOf(item.getQuantity());
            
            BigDecimal oldPrice = item.getProduct().getPrice();
            if (item.getProduct().getOldPrice() != null) {
                oldPrice = item.getProduct().getOldPrice();
            }
            if (item.getVariant() != null) {
                oldPrice = oldPrice.add(item.getVariant().getPriceDiff());
            }

            cartTotal = cartTotal.add(oldPrice.multiply(qty));
            cartFinal = cartFinal.add(price.multiply(qty));
        }

        BigDecimal deliveryCost = request.getDeliveryMethod() == DeliveryMethod.COURIER 
                ? calculateDeliveryCost(cartFinal) 
                : BigDecimal.ZERO;

        BigDecimal totalAmount = cartTotal.add(deliveryCost);
        BigDecimal finalAmount = cartFinal.add(deliveryCost);
        BigDecimal discountAmount = cartTotal.subtract(cartFinal);

        Address address = null;
        PickupPoint pickupPoint = null;

        if (request.getDeliveryMethod() == DeliveryMethod.COURIER) {
            if (request.getDeliveryAddressId() != null) {
                address = addressRepository.findById(request.getDeliveryAddressId())
                        .orElseThrow(() -> new IllegalArgumentException("Address not found"));
            } else {
                if (request.getRegion() == null || request.getCity() == null || request.getStreet() == null || request.getHouse() == null) {
                    throw new IllegalArgumentException("Full address details are required for courier delivery");
                }
                address = Address.builder()
                        .user(user)
                        .region(request.getRegion())
                        .city(request.getCity())
                        .street(request.getStreet())
                        .house(request.getHouse())
                        .isDefault(true)
                        .build();
                address = addressRepository.save(address);
            }
        } else {
            if (request.getPickupPointId() == null) {
                throw new IllegalArgumentException("Pickup point ID is required for pickup delivery");
            }
            pickupPoint = pickupPointRepository.findById(request.getPickupPointId())
                    .orElseThrow(() -> new IllegalArgumentException("Pickup point not found"));
        }

        String orderNumber = "ORD-" + System.currentTimeMillis() + "-" + (int)(Math.random() * 900 + 100);

        OrderStatus initialStatus = OrderStatus.PENDING;
        PaymentStatus paymentStatus = PaymentStatus.UNPAID;

        if (request.getPaymentMethod() == PaymentMethod.CASH) {
            initialStatus = OrderStatus.PROCESSING;
        }

        Order order = Order.builder()
                .orderNumber(orderNumber)
                .user(user)
                .status(initialStatus)
                .deliveryMethod(request.getDeliveryMethod())
                .deliveryAddress(address)
                .pickupPoint(pickupPoint)
                .paymentMethod(request.getPaymentMethod())
                .paymentStatus(paymentStatus)
                .totalAmount(totalAmount)
                .discountAmount(discountAmount)
                .finalAmount(finalAmount)
                .build();

        order = orderRepository.save(order);

        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();
            ProductVariant variant = cartItem.getVariant();
            int qty = cartItem.getQuantity();

            if (variant != null) {
                if (variant.getStockQuantity() < qty) {
                    throw new IllegalStateException("Not enough stock for variant " + variant.getAttributeValue() + " of product " + product.getName());
                }
                variant.setStockQuantity(variant.getStockQuantity() - qty);
                productVariantRepository.save(variant);
            } else {
                if (product.getStockQuantity() < qty) {
                    throw new IllegalStateException("Not enough stock for product " + product.getName());
                }
                product.setStockQuantity(product.getStockQuantity() - qty);
                productRepository.save(product);
            }

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .productNameSnapshot(product.getName())
                    .priceSnapshot(cartItem.getPriceSnapshot())
                    .quantity(qty)
                    .build();
            orderItemRepository.save(orderItem);
        }

        if (request.getPaymentMethod() == PaymentMethod.TURON_INSTALLMENT) {
            if (request.getInstallmentMonths() == null || request.getInstallmentMonths() < 3) {
                throw new IllegalArgumentException("Installment months are required and must be at least 3 months");
            }
            int months = request.getInstallmentMonths();
            BigDecimal monthly = finalAmount.divide(BigDecimal.valueOf(months), 2, RoundingMode.HALF_UP);
            InstallmentPlan plan = InstallmentPlan.builder()
                    .order(order)
                    .months(months)
                    .monthlyPayment(monthly)
                    .provider("Turon Bank")
                    .build();
            installmentPlanRepository.save(plan);
        } else if (request.getPaymentMethod() == PaymentMethod.CLICK || request.getPaymentMethod() == PaymentMethod.PAYME) {
            Payment payment = Payment.builder()
                    .order(order)
                    .provider(request.getPaymentMethod() == PaymentMethod.CLICK ? PaymentProvider.CLICK : PaymentProvider.PAYME)
                    .amount(finalAmount)
                    .status(TransactionStatus.PENDING)
                    .build();
            paymentRepository.save(payment);
        }

        cartItemRepository.deleteByCartId(cart.getId());

        Notification notification = Notification.builder()
                .user(user)
                .type("order_status_changed")
                .message("Sizning " + orderNumber + " buyurtmangiz qabul qilindi. Holati: " + initialStatus)
                .build();
        notificationRepository.save(notification);

        return order;
    }

    @Override
    @Transactional
    public void processClickWebhook(String transactionId, String orderNumber, String amount, String status, String signature) {
        logger.info("[CLICK WEBHOOK] Received callback for Order: {}, Transaction: {}, Amount: {}, Status: {}, Signature: {}", 
                orderNumber, transactionId, amount, status, signature);
        
        if (signature == null || signature.isEmpty()) {
            throw new IllegalArgumentException("Invalid signature");
        }

        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        Payment payment = paymentRepository.findByOrderId(order.getId()).stream().findFirst().orElseGet(() -> {
            Payment p = Payment.builder()
                    .order(order)
                    .provider(PaymentProvider.CLICK)
                    .amount(order.getFinalAmount())
                    .status(TransactionStatus.PENDING)
                    .build();
            return paymentRepository.save(p);
        });

        if ("success".equalsIgnoreCase(status) || "1".equals(status)) {
            payment.setStatus(TransactionStatus.SUCCESS);
            payment.setTransactionId(transactionId);
            payment.setPaidAt(LocalDateTime.now());
            paymentRepository.save(payment);

            order.setPaymentStatus(PaymentStatus.PAID);
            order.setStatus(OrderStatus.PROCESSING);
            orderRepository.save(order);

            Notification notification = Notification.builder()
                    .user(order.getUser())
                    .type("order_status_changed")
                    .message("Click to'lovi qabul qilindi. " + orderNumber + " buyurtmangiz tayyorlanmoqda.")
                    .build();
            notificationRepository.save(notification);
        } else {
            payment.setStatus(TransactionStatus.FAILED);
            payment.setTransactionId(transactionId);
            paymentRepository.save(payment);

            cancelOrderAndRestoreStock(order, "To'lov amalga oshmadi.");
        }
    }

    @Override
    @Transactional
    public void processPaymeWebhook(String transactionId, String orderNumber, String amount, String status, String signature) {
        logger.info("[PAYME WEBHOOK] Received callback for Order: {}, Transaction: {}, Amount: {}, Status: {}, Signature: {}", 
                orderNumber, transactionId, amount, status, signature);

        if (signature == null || signature.isEmpty()) {
            throw new IllegalArgumentException("Invalid signature");
        }

        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        Payment payment = paymentRepository.findByOrderId(order.getId()).stream().findFirst().orElseGet(() -> {
            Payment p = Payment.builder()
                    .order(order)
                    .provider(PaymentProvider.PAYME)
                    .amount(order.getFinalAmount())
                    .status(TransactionStatus.PENDING)
                    .build();
            return paymentRepository.save(p);
        });

        if ("success".equalsIgnoreCase(status) || "2".equals(status)) {
            payment.setStatus(TransactionStatus.SUCCESS);
            payment.setTransactionId(transactionId);
            payment.setPaidAt(LocalDateTime.now());
            paymentRepository.save(payment);

            order.setPaymentStatus(PaymentStatus.PAID);
            order.setStatus(OrderStatus.PROCESSING);
            orderRepository.save(order);

            Notification notification = Notification.builder()
                    .user(order.getUser())
                    .type("order_status_changed")
                    .message("Payme to'lovi qabul qilindi. " + orderNumber + " buyurtmangiz tayyorlanmoqda.")
                    .build();
            notificationRepository.save(notification);
        } else {
            payment.setStatus(TransactionStatus.FAILED);
            payment.setTransactionId(transactionId);
            paymentRepository.save(payment);

            cancelOrderAndRestoreStock(order, "To'lov bekor qilindi yoki amalga oshmadi.");
        }
    }

    private void cancelOrderAndRestoreStock(Order order, String reason) {
        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);

        List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
        for (OrderItem item : items) {
            Product product = item.getProduct();
            
            // To restore variants correctly, we'd look up variant snapshots in cart.
            // For now, restore base product stock.
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
            productRepository.save(product);
        }

        Notification notification = Notification.builder()
                .user(order.getUser())
                .type("order_status_changed")
                .message("Sizning " + order.getOrderNumber() + " buyurtmangiz bekor qilindi. Sabab: " + reason)
                .build();
        notificationRepository.save(notification);
    }
}
