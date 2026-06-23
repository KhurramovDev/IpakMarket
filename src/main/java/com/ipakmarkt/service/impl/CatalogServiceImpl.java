package com.ipakmarkt.service.impl;

import com.ipakmarkt.dto.CategoryNodeDto;
import com.ipakmarkt.entity.*;
import com.ipakmarkt.repository.*;
import com.ipakmarkt.service.CatalogService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CatalogServiceImpl implements CatalogService {

    private final CategoryRepository categoryRepository;
    private final BannerRepository bannerRepository;
    private final ProductRepository productRepository;
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;

    public CatalogServiceImpl(
            CategoryRepository categoryRepository,
            BannerRepository bannerRepository,
            ProductRepository productRepository,
            ReviewRepository reviewRepository,
            UserRepository userRepository) {
        this.categoryRepository = categoryRepository;
        this.bannerRepository = bannerRepository;
        this.productRepository = productRepository;
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Cacheable(value = "categoriesTree")
    public List<CategoryNodeDto> getCategoryTree() {
        List<Category> allCategories = categoryRepository.findByIsActiveTrueOrderByDisplayOrderAsc();
        
        // Find roots
        List<Category> roots = allCategories.stream()
                .filter(c -> c.getParent() == null)
                .collect(Collectors.toList());

        // Map to DTO recursively
        return roots.stream()
                .map(root -> mapToNode(root, allCategories))
                .collect(Collectors.toList());
    }

    private CategoryNodeDto mapToNode(Category category, List<Category> allCategories) {
        CategoryNodeDto dto = new CategoryNodeDto();
        dto.setId(category.getId());
        dto.setNameUz(category.getNameUz());
        dto.setNameRu(category.getNameRu());
        dto.setSlug(category.getSlug());
        dto.setIcon3dUrl(category.getIcon3dUrl());

        List<CategoryNodeDto> children = allCategories.stream()
                .filter(c -> c.getParent() != null && c.getParent().getId().equals(category.getId()))
                .map(c -> mapToNode(c, allCategories))
                .collect(Collectors.toList());
        dto.setChildren(children);

        return dto;
    }

    @Override
    public List<Category> getHomeGridCategories() {
        List<Category> all = categoryRepository.findByIsActiveTrueOrderByDisplayOrderAsc();
        return all.stream()
                .filter(c -> c.getIcon3dUrl() != null && !c.getIcon3dUrl().isEmpty())
                .limit(6)
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "activeBanners")
    public List<Banner> getActiveBanners() {
        return bannerRepository.findActiveBanners(LocalDateTime.now());
    }

    @Override
    public Page<Product> getProducts(Long categoryId, Long brandId, BigDecimal minPrice, BigDecimal maxPrice, Boolean isNew, int page, int size, String sort) {
        Pageable pageable;
        if (sort != null && !sort.isEmpty()) {
            String[] parts = sort.split(",");
            Sort.Direction direction = parts.length > 1 && parts[1].equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
            pageable = PageRequest.of(page, size, Sort.by(direction, parts[0]));
        } else {
            pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        }
        return productRepository.filterProducts(categoryId, brandId, minPrice, maxPrice, isNew, pageable);
    }

    @Override
    public Product getProductDetails(String slug) {
        return productRepository.findBySlugAndIsActiveTrue(slug)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with slug: " + slug));
    }

    @Override
    @Cacheable(value = "autocomplete", key = "#query")
    public List<String> autocomplete(String query) {
        if (query == null || query.trim().length() < 2) {
            return Collections.emptyList();
        }
        return productRepository.autocompleteSearch(query.trim().toLowerCase(), PageRequest.of(0, 10));
    }

    @Override
    @Transactional
    public Review createReview(UUID userId, Long productId, int rating, String comment) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        Review review = Review.builder()
                .user(user)
                .product(product)
                .rating(rating)
                .comment(comment)
                .build();
        review = reviewRepository.save(review);

        // Recalculate rating
        List<Review> reviews = reviewRepository.findByProductIdOrderByCreatedAtDesc(productId);
        int totalRating = 0;
        for (Review r : reviews) {
            totalRating += r.getRating();
        }
        BigDecimal avg = BigDecimal.valueOf(totalRating).divide(BigDecimal.valueOf(reviews.size()), 2, RoundingMode.HALF_UP);
        
        product.setRatingAvg(avg);
        product.setReviewsCount(reviews.size());
        productRepository.save(product);

        return review;
    }
}
