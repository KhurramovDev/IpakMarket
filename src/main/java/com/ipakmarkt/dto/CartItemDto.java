package com.ipakmarkt.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CartItemDto {
    private Long id;
    private Long productId;
    private String productName;
    private String productSlug;
    private String mainImageUrl;
    private Long variantId;
    private String variantAttributeName;
    private String variantAttributeValue;
    private int quantity;
    private BigDecimal price;
    private BigDecimal oldPrice;
}
