package com.aigateway.ai_gateway.file;

import com.aigateway.ai_gateway.product.Product;
import com.aigateway.ai_gateway.product.ProductRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class ProductSeeder implements ApplicationRunner {
    private final ProductRepository repository;

    public ProductSeeder(ProductRepository repository) {
        this.repository = repository;
    }
    
    @Override
    public void run(ApplicationArguments args) {
        if (repository.count() > 0) return;
        repository.saveAll(List.of(
                new Product(101L, "Wireless Mouse", new BigDecimal("19.99"), "USD", 150),
                new Product(123L, "Mechanical Keyboard", new BigDecimal("89.50"), "USD", 40),
                new Product(145L, "USB-C Hub", new BigDecimal("34.00"), "USD", 0)));
    }
}