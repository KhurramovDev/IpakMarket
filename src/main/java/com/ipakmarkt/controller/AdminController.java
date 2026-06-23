package com.ipakmarkt.controller;

import com.ipakmarkt.entity.*;
import com.ipakmarkt.repository.*;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BannerRepository bannerRepository;
    private final BrandRepository brandRepository;
    private final NotificationRepository notificationRepository;
    private final ProductImageRepository productImageRepository;

    public AdminController(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            BannerRepository bannerRepository,
            BrandRepository brandRepository,
            NotificationRepository notificationRepository,
            ProductImageRepository productImageRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.bannerRepository = bannerRepository;
        this.brandRepository = brandRepository;
        this.notificationRepository = notificationRepository;
        this.productImageRepository = productImageRepository;
    }

    // === Orders ===
    @GetMapping("/orders")
    public ResponseEntity<List<Order>> getAllOrders() {
        List<Order> orders = orderRepository.findAll();
        // Sort descending manually to avoid mapping complex Pageable from React/Vue easily
        orders.sort((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()));
        return ResponseEntity.ok(orders);
    }

    @PatchMapping("/orders/{id}/status")
    @Transactional
    public ResponseEntity<Order> updateOrderStatus(
            @PathVariable Long id,
            @RequestParam OrderStatus status,
            @RequestParam(required = false) String reason) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        OrderStatus oldStatus = order.getStatus();
        if (oldStatus == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Cannot change status of a cancelled order");
        }

        order.setStatus(status);

        if (status == OrderStatus.DELIVERED) {
            if (order.getPaymentMethod() == PaymentMethod.CASH) {
                order.setPaymentStatus(PaymentStatus.PAID);
            }
        } else if (status == OrderStatus.CANCELLED) {
            // Restore stock
            List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
            for (OrderItem item : items) {
                Product product = item.getProduct();
                product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
                productRepository.save(product);
            }
        }

        order = orderRepository.save(order);

        // Notify user
        String msg = "Sizning " + order.getOrderNumber() + " buyurtmangiz holati o'zgardi: " + status;
        if (reason != null && !reason.isEmpty()) {
            msg += ". Izoh: " + reason;
        }
        Notification notification = Notification.builder()
                .user(order.getUser())
                .type("order_status_changed")
                .message(msg)
                .isRead(false)
                .build();
        notificationRepository.save(notification);

        return ResponseEntity.ok(order);
    }

    // === Products ===
    @PostMapping("/products")
    @Transactional
    public ResponseEntity<Product> createProduct(@RequestBody Product productRequest) {
        // Resolve Category and Brand if they exist
        Category category = categoryRepository.findById(productRequest.getCategory().getId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
        Brand brand = null;
        if (productRequest.getBrand() != null && productRequest.getBrand().getId() != null) {
            brand = brandRepository.findById(productRequest.getBrand().getId())
                    .orElse(null);
        }

        Product product = Product.builder()
                .category(category)
                .brand(brand)
                .sku(productRequest.getSku() != null ? productRequest.getSku() : "SKU-" + System.currentTimeMillis())
                .name(productRequest.getName())
                .slug(productRequest.getSlug() != null ? productRequest.getSlug() : productRequest.getName().toLowerCase().replaceAll("[^a-z0-9]", "-") + "-" + System.currentTimeMillis())
                .description(productRequest.getDescription())
                .characteristics(productRequest.getCharacteristics())
                .price(productRequest.getPrice())
                .oldPrice(productRequest.getOldPrice())
                .discountPercent(productRequest.getDiscountPercent())
                .stockQuantity(productRequest.getStockQuantity() != null ? productRequest.getStockQuantity() : 0)
                .ratingAvg(BigDecimal.ZERO)
                .reviewsCount(0)
                .isNew(productRequest.isNew())
                .isActive(true)
                .build();

        Product savedProduct = productRepository.save(product);

        // Save images
        if (productRequest.getImages() != null && !productRequest.getImages().isEmpty()) {
            for (int i = 0; i < productRequest.getImages().size(); i++) {
                ProductImage img = productRequest.getImages().get(i);
                if (img.getImageUrl() != null && !img.getImageUrl().isBlank()) {
                    ProductImage image = ProductImage.builder()
                            .product(savedProduct)
                            .imageUrl(img.getImageUrl())
                            .isMain(i == 0)
                            .displayOrder(i)
                            .build();
                    productImageRepository.save(image);
                }
            }
        }

        return ResponseEntity.ok(productRepository.findById(savedProduct.getId()).orElse(savedProduct));
    }

    @PutMapping("/products/{id}")
    @Transactional
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody Product productRequest) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        if (productRequest.getCategory() != null && productRequest.getCategory().getId() != null) {
            Category category = categoryRepository.findById(productRequest.getCategory().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Category not found"));
            product.setCategory(category);
        }

        if (productRequest.getBrand() != null && productRequest.getBrand().getId() != null) {
            Brand brand = brandRepository.findById(productRequest.getBrand().getId())
                    .orElse(null);
            product.setBrand(brand);
        }

        if (productRequest.getName() != null) product.setName(productRequest.getName());
        if (productRequest.getSku() != null) product.setSku(productRequest.getSku());
        if (productRequest.getSlug() != null) product.setSlug(productRequest.getSlug());
        if (productRequest.getDescription() != null) product.setDescription(productRequest.getDescription());
        if (productRequest.getCharacteristics() != null) product.setCharacteristics(productRequest.getCharacteristics());
        if (productRequest.getPrice() != null) product.setPrice(productRequest.getPrice());
        if (productRequest.getOldPrice() != null) product.setOldPrice(productRequest.getOldPrice());
        if (productRequest.getDiscountPercent() != null) product.setDiscountPercent(productRequest.getDiscountPercent());
        if (productRequest.getStockQuantity() != null) product.setStockQuantity(productRequest.getStockQuantity());
        product.setNew(productRequest.isNew());
        product.setActive(productRequest.isActive());

        productRepository.save(product);

        // Update images if provided
        if (productRequest.getImages() != null) {
            // Delete old images
            List<ProductImage> oldImages = productImageRepository.findByProductIdOrderByDisplayOrderAsc(id);
            productImageRepository.deleteAll(oldImages);

            // Save new images
            for (int i = 0; i < productRequest.getImages().size(); i++) {
                ProductImage img = productRequest.getImages().get(i);
                if (img.getImageUrl() != null && !img.getImageUrl().isBlank()) {
                    ProductImage image = ProductImage.builder()
                            .product(product)
                            .imageUrl(img.getImageUrl())
                            .isMain(i == 0)
                            .displayOrder(i)
                            .build();
                    productImageRepository.save(image);
                }
            }
        }

        return ResponseEntity.ok(productRepository.findById(id).orElse(product));
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        product.setActive(false);
        productRepository.save(product);
        return ResponseEntity.ok("Product deactivated successfully");
    }

    // === Categories ===
    @PostMapping("/categories")
    public ResponseEntity<Category> createCategory(@RequestBody Category categoryRequest) {
        Category parent = null;
        if (categoryRequest.getParent() != null && categoryRequest.getParent().getId() != null) {
            parent = categoryRepository.findById(categoryRequest.getParent().getId())
                    .orElse(null);
        }

        Category category = Category.builder()
                .parent(parent)
                .nameUz(categoryRequest.getNameUz())
                .nameRu(categoryRequest.getNameRu())
                .slug(categoryRequest.getSlug() != null ? categoryRequest.getSlug() : categoryRequest.getNameUz().toLowerCase().replaceAll("[^a-z0-9]", "-"))
                .icon3dUrl(categoryRequest.getIcon3dUrl())
                .displayOrder(categoryRequest.getDisplayOrder() != null ? categoryRequest.getDisplayOrder() : 0)
                .isActive(true)
                .build();

        return ResponseEntity.ok(categoryRepository.save(category));
    }

    // === Banners ===
    @PostMapping("/banners")
    public ResponseEntity<Banner> createBanner(@RequestBody Banner bannerRequest) {
        Banner banner = Banner.builder()
                .imageUrl(bannerRequest.getImageUrl())
                .title(bannerRequest.getTitle())
                .linkUrl(bannerRequest.getLinkUrl())
                .displayOrder(bannerRequest.getDisplayOrder() != null ? bannerRequest.getDisplayOrder() : 0)
                .startDate(bannerRequest.getStartDate())
                .endDate(bannerRequest.getEndDate())
                .isActive(bannerRequest.isActive())
                .build();

        return ResponseEntity.ok(bannerRepository.save(banner));
    }
}
