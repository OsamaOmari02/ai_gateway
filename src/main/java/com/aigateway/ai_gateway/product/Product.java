package com.aigateway.ai_gateway.product;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Product {
    @Id
    private Long id;

    private String name;

    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    private String currency;

    private Integer stock;

    private Instant createdAt;

    public Product(Long id, String name, BigDecimal price, String currency, Integer stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.currency = currency;
        this.stock = stock;
        this.createdAt = Instant.now();
    }
}
