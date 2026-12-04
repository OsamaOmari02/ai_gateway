package com.aigateway.ai_gateway.product.dto;

import com.aigateway.ai_gateway.product.Product;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductResponse(Long id, String name, BigDecimal price, String currency, Integer stock) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(product.getId(),
                product.getName(),
                product.getPrice(),
                product.getCurrency(),
                product.getStock()
        );
    }
}
