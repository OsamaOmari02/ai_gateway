package com.aigateway.ai_gateway.product;

import com.aigateway.ai_gateway.common.ResourceNotFoundException;
import com.aigateway.ai_gateway.product.dto.ProductResponse;
import org.springframework.stereotype.Service;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductResponse getById(Long id) {
        return productRepository.findById(id)
                .map(ProductResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Product request " + id + " not found"));
    }
}
