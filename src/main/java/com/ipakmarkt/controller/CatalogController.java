package com.ipakmarkt.controller;

import com.ipakmarkt.dto.CategoryNodeDto;
import com.ipakmarkt.dto.ReviewRequest;
import com.ipakmarkt.entity.Banner;
import com.ipakmarkt.entity.Category;
import com.ipakmarkt.entity.Product;
import com.ipakmarkt.entity.Review;
import com.ipakmarkt.security.CustomUserDetails;
import com.ipakmarkt.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/categories/tree")
    public ResponseEntity<List<CategoryNodeDto>> getCategoryTree() {
        return ResponseEntity.ok(catalogService.getCategoryTree());
    }

    @GetMapping("/categories/home-grid")
    public ResponseEntity<List<Category>> getHomeGridCategories() {
        return ResponseEntity.ok(catalogService.getHomeGridCategories());
    }

    @GetMapping("/banners/active")
    public ResponseEntity<List<Banner>> getActiveBanners() {
        return ResponseEntity.ok(catalogService.getActiveBanners());
    }

    @GetMapping("/products")
    public ResponseEntity<Page<Product>> getProducts(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Boolean isNew,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) String sort) {
        Page<Product> products = catalogService.getProducts(categoryId, brandId, minPrice, maxPrice, isNew, page, size, sort);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/products/{slug}")
    public ResponseEntity<Product> getProductDetails(@PathVariable String slug) {
        return ResponseEntity.ok(catalogService.getProductDetails(slug));
    }

    @GetMapping("/products/search")
    public ResponseEntity<List<String>> autocomplete(@RequestParam String q) {
        return ResponseEntity.ok(catalogService.autocomplete(q));
    }

    @PostMapping("/products/{id}/reviews")
    public ResponseEntity<Review> createReview(
            @PathVariable("id") Long productId,
            @Valid @RequestBody ReviewRequest request,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        if (currentUser == null) {
            return ResponseEntity.status(401).build();
        }
        Review review = catalogService.createReview(currentUser.getId(), productId, request.getRating(), request.getComment());
        return ResponseEntity.ok(review);
    }
}
