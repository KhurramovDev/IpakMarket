package com.ipakmarkt.service.impl;

import com.ipakmarkt.dto.CartDto;
import com.ipakmarkt.dto.CartItemDto;
import com.ipakmarkt.entity.*;
import com.ipakmarkt.repository.*;
import com.ipakmarkt.service.CartService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final ProductImageRepository productImageRepository;

    public CartServiceImpl(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            UserRepository userRepository,
            ProductRepository productRepository,
            ProductVariantRepository productVariantRepository,
            ProductImageRepository productImageRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.productVariantRepository = productVariantRepository;
        this.productImageRepository = productImageRepository;
    }

    private Cart getOrCreateCart(UUID userId, String sessionId) {
        if (userId != null) {
            return cartRepository.findByUserId(userId).orElseGet(() -> {
                User user = userRepository.findById(userId).orElseThrow();
                Cart cart = Cart.builder().user(user).build();
                return cartRepository.save(cart);
            });
        } else if (sessionId != null && !sessionId.isEmpty()) {
            return cartRepository.findBySessionId(sessionId).orElseGet(() -> {
                Cart cart = Cart.builder().sessionId(sessionId).build();
                return cartRepository.save(cart);
            });
        }
        throw new IllegalArgumentException("Either userId or sessionId must be provided");
    }

    private CartDto buildCartDto(Cart cart) {
        CartDto dto = new CartDto();
        dto.setId(cart.getId());

        List<CartItem> items = cartItemRepository.findByCartId(cart.getId());
        List<CartItemDto> itemDtos = items.stream().map(item -> {
            CartItemDto itemDto = new CartItemDto();
            itemDto.setId(item.getId());
            itemDto.setProductId(item.getProduct().getId());
            itemDto.setProductName(item.getProduct().getName());
            itemDto.setProductSlug(item.getProduct().getSlug());
            itemDto.setQuantity(item.getQuantity());

            // Image
            List<ProductImage> images = productImageRepository.findByProductIdOrderByDisplayOrderAsc(item.getProduct().getId());
            String mainImage = images.stream().filter(ProductImage::isMain).map(ProductImage::getImageUrl).findFirst()
                    .orElse(images.isEmpty() ? null : images.get(0).getImageUrl());
            itemDto.setMainImageUrl(mainImage);

            // Price snapshot
            itemDto.setPrice(item.getPriceSnapshot());
            
            // Check original prices
            if (item.getProduct().getOldPrice() != null) {
                itemDto.setOldPrice(item.getProduct().getOldPrice());
            }

            if (item.getVariant() != null) {
                itemDto.setVariantId(item.getVariant().getId());
                itemDto.setVariantAttributeName(item.getVariant().getAttributeName());
                itemDto.setVariantAttributeValue(item.getVariant().getAttributeValue());
                BigDecimal variantPrice = item.getProduct().getPrice().add(item.getVariant().getPriceDiff());
                itemDto.setPrice(variantPrice);
            }

            return itemDto;
        }).collect(Collectors.toList());

        dto.setItems(itemDtos);

        BigDecimal total = BigDecimal.ZERO;
        BigDecimal finalAmount = BigDecimal.ZERO;
        for (CartItemDto idto : itemDtos) {
            BigDecimal itemPrice = idto.getPrice();
            BigDecimal itemQty = BigDecimal.valueOf(idto.getQuantity());
            
            BigDecimal oldPrice = idto.getOldPrice() != null ? idto.getOldPrice() : itemPrice;
            total = total.add(oldPrice.multiply(itemQty));
            finalAmount = finalAmount.add(itemPrice.multiply(itemQty));
        }

        dto.setTotalAmount(total);
        dto.setFinalAmount(finalAmount);
        dto.setDiscountAmount(total.subtract(finalAmount));

        return dto;
    }

    @Override
    public CartDto getCartSummary(UUID userId, String sessionId) {
        Cart cart = getOrCreateCart(userId, sessionId);
        return buildCartDto(cart);
    }

    @Override
    @Transactional
    public CartDto addToCart(UUID userId, String sessionId, Long productId, Long variantId, int quantity) {
        Cart cart = getOrCreateCart(userId, sessionId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        ProductVariant variant = null;
        int stockAvailable = product.getStockQuantity();

        if (variantId != null) {
            variant = productVariantRepository.findById(variantId)
                    .orElseThrow(() -> new IllegalArgumentException("Product variant not found"));
            stockAvailable = variant.getStockQuantity();
        }

        Optional<CartItem> existingItemOpt;
        if (variant != null) {
            existingItemOpt = cartItemRepository.findByCartIdAndProductIdAndVariantId(cart.getId(), productId, variantId);
        } else {
            existingItemOpt = cartItemRepository.findByCartIdAndProductIdAndVariantIsNull(cart.getId(), productId);
        }

        BigDecimal priceSnap = product.getPrice();
        if (variant != null) {
            priceSnap = priceSnap.add(variant.getPriceDiff());
        }

        CartItem item;
        if (existingItemOpt.isPresent()) {
            item = existingItemOpt.get();
            int newQty = item.getQuantity() + quantity;
            if (newQty > stockAvailable) {
                throw new IllegalArgumentException("Requested quantity exceeds available stock (" + stockAvailable + ")");
            }
            item.setQuantity(newQty);
            item.setPriceSnapshot(priceSnap);
        } else {
            if (quantity > stockAvailable) {
                throw new IllegalArgumentException("Requested quantity exceeds available stock (" + stockAvailable + ")");
            }
            item = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .variant(variant)
                    .quantity(quantity)
                    .priceSnapshot(priceSnap)
                    .build();
        }

        cartItemRepository.save(item);
        return buildCartDto(cart);
    }

    @Override
    @Transactional
    public CartDto updateQuantity(UUID userId, String sessionId, Long cartItemId, int quantity) {
        Cart cart = getOrCreateCart(userId, sessionId);
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new IllegalArgumentException("Cart item not found"));

        if (!item.getCart().getId().equals(cart.getId())) {
            throw new IllegalArgumentException("Cart item does not belong to user cart");
        }

        int stockAvailable = item.getProduct().getStockQuantity();
        if (item.getVariant() != null) {
            stockAvailable = item.getVariant().getStockQuantity();
        }

        if (quantity > stockAvailable) {
            throw new IllegalArgumentException("Requested quantity exceeds available stock (" + stockAvailable + ")");
        }

        item.setQuantity(quantity);
        cartItemRepository.save(item);

        return buildCartDto(cart);
    }

    @Override
    @Transactional
    public CartDto removeFromCart(UUID userId, String sessionId, Long cartItemId) {
        Cart cart = getOrCreateCart(userId, sessionId);
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new IllegalArgumentException("Cart item not found"));

        if (!item.getCart().getId().equals(cart.getId())) {
            throw new IllegalArgumentException("Cart item does not belong to user cart");
        }

        cartItemRepository.delete(item);
        return buildCartDto(cart);
    }

    @Override
    @Transactional
    public void mergeCart(UUID userId, String sessionId) {
        if (userId == null || sessionId == null || sessionId.isEmpty()) {
            return;
        }

        Optional<Cart> guestCartOpt = cartRepository.findBySessionId(sessionId);
        if (guestCartOpt.isEmpty()) {
            return;
        }

        Cart guestCart = guestCartOpt.get();
        Cart userCart = getOrCreateCart(userId, null);

        List<CartItem> guestItems = cartItemRepository.findByCartId(guestCart.getId());
        List<CartItem> userItems = cartItemRepository.findByCartId(userCart.getId());

        for (CartItem guestItem : guestItems) {
            Optional<CartItem> matchingUserItemOpt = userItems.stream().filter(ui -> 
                ui.getProduct().getId().equals(guestItem.getProduct().getId()) &&
                Objects.equals(ui.getVariant() != null ? ui.getVariant().getId() : null,
                               guestItem.getVariant() != null ? guestItem.getVariant().getId() : null)
            ).findFirst();

            if (matchingUserItemOpt.isPresent()) {
                CartItem userItem = matchingUserItemOpt.get();
                userItem.setQuantity(userItem.getQuantity() + guestItem.getQuantity());
                cartItemRepository.save(userItem);
                cartItemRepository.delete(guestItem);
            } else {
                guestItem.setCart(userCart);
                cartItemRepository.save(guestItem);
            }
        }

        cartRepository.delete(guestCart);
    }
}
