package com.ipakmarkt.dto;

import com.ipakmarkt.entity.DeliveryMethod;
import com.ipakmarkt.entity.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderRequest {
    @NotNull
    private DeliveryMethod deliveryMethod;
    
    private Long deliveryAddressId;
    
    private Long pickupPointId;
    
    private String region;
    private String city;
    private String street;
    private String house;
    
    @NotNull
    private PaymentMethod paymentMethod;
    
    private Integer installmentMonths;
}
