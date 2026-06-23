package com.ipakmarkt.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class OrderPreviewResponse {
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal deliveryCost;
    private BigDecimal finalAmount;
}
