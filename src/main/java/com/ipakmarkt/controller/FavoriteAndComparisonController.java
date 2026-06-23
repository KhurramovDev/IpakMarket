package com.ipakmarkt.controller;

import com.ipakmarkt.entity.Comparison;
import com.ipakmarkt.entity.Favorite;
import com.ipakmarkt.entity.Product;
import com.ipakmarkt.entity.User;
import com.ipakmarkt.repository.ComparisonRepository;
import com.ipakmarkt.repository.FavoriteRepository;
import com.ipakmarkt.repository.ProductRepository;
import com.ipakmarkt.repository.UserRepository;
import com.ipakmarkt.security.CustomUserDetails;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping
public class FavoriteAndComparisonController {

    private final FavoriteRepository favoriteRepository;
    private final ComparisonRepository comparisonRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public FavoriteAndComparisonController(
            FavoriteRepository favoriteRepository,
            ComparisonRepository comparisonRepository,
            ProductRepository productRepository,
            UserRepository userRepository) {
        this.favoriteRepository = favoriteRepository;
        this.comparisonRepository = comparisonRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/favorites/{productId}")
    @Transactional
    public ResponseEntity<String> addToFavorites(
            @PathVariable Long productId,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        if (currentUser == null) {
            return ResponseEntity.status(401).build();
        }
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        if (!favoriteRepository.existsByUserIdAndProductId(user.getId(), productId)) {
            Favorite favorite = Favorite.builder()
                    .user(user)
                    .product(product)
                    .build();
            favoriteRepository.save(favorite);
        }
        return ResponseEntity.ok("Added to favorites");
    }

    @DeleteMapping("/favorites/{productId}")
    @Transactional
    public ResponseEntity<String> removeFromFavorites(
            @PathVariable Long productId,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        if (currentUser == null) {
            return ResponseEntity.status(401).build();
        }
        favoriteRepository.deleteByUserIdAndProductId(currentUser.getId(), productId);
        return ResponseEntity.ok("Removed from favorites");
    }

    @GetMapping("/favorites")
    public ResponseEntity<List<Favorite>> getFavorites(@AuthenticationPrincipal CustomUserDetails currentUser) {
        if (currentUser == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(favoriteRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getId()));
    }

    @PostMapping("/comparisons/{productId}")
    @Transactional
    public ResponseEntity<String> addToComparisons(
            @PathVariable Long productId,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        if (currentUser == null) {
            return ResponseEntity.status(401).build();
        }
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        if (!comparisonRepository.existsByUserIdAndProductId(user.getId(), productId)) {
            Comparison comparison = Comparison.builder()
                    .user(user)
                    .product(product)
                    .build();
            comparisonRepository.save(comparison);
        }
        return ResponseEntity.ok("Added to comparisons");
    }

    @DeleteMapping("/comparisons/{productId}")
    @Transactional
    public ResponseEntity<String> removeFromComparisons(
            @PathVariable Long productId,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        if (currentUser == null) {
            return ResponseEntity.status(401).build();
        }
        comparisonRepository.deleteByUserIdAndProductId(currentUser.getId(), productId);
        return ResponseEntity.ok("Removed from comparisons");
    }

    @GetMapping("/comparisons")
    public ResponseEntity<List<Comparison>> getComparisons(@AuthenticationPrincipal CustomUserDetails currentUser) {
        if (currentUser == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(comparisonRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getId()));
    }
}
