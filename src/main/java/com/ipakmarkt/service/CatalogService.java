package com.ipakmarkt.service;

import com.ipakmarkt.dto.CategoryNodeDto;
import com.ipakmarkt.entity.Banner;
import com.ipakmarkt.entity.Category;
import com.ipakmarkt.entity.Product;
import com.ipakmarkt.entity.Review;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface CatalogService {
    List<CategoryNodeDto> getCategoryTree();
    List<Category> getHomeGridCategories();
    List<Banner> getActiveBanners();
    Page<Product> getProducts(Long categoryId, Long brandId, BigDecimal minPrice, BigDecimal maxPrice, Boolean isNew, int page, int size, String sort);
    Product getProductDetails(String slug);
    List<String> autocomplete(String query);
    Review createReview(UUID userId, Long productId, int rating, String comment);
}
