package com.aigateway.ai_gateway.product;

import com.aigateway.ai_gateway.common.ResourceNotFoundException;
import com.aigateway.ai_gateway.openai.RequestedToolCall;
import com.aigateway.ai_gateway.openai.ToolDefinition;
import com.aigateway.ai_gateway.product.dto.ProductResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class ProductToolExecutor {
    private final ProductService productService;
    private final ObjectMapper objectMapper;

    public static final ToolDefinition GET_PRODUCT = new ToolDefinition(
            "get_product",
            "Look up a product by its numeric id. Returns its name, price, currency and stock.",
            Map.of("type", "object",
                    "properties", Map.of("product_id",
                            Map.of("type", "integer", "description", "The product id")),
                    "required", List.of("product_id"),
                    "additionalProperties", false));

    public ProductToolExecutor(ProductService productService, ObjectMapper objectMapper) {
        this.productService = productService;
        this.objectMapper = objectMapper;
    }

    public record ToolResult(boolean ok, String json) {
    }

    private record GetProductArgs(@JsonProperty("product_id") Long productId) {
    }

    public ToolResult execute(RequestedToolCall call) {
        if (!"get_product".equals(call.name())) {
            return error("unknown_tool");
        }
        GetProductArgs args;
        try {
            args = objectMapper.readValue(call.arguments(), GetProductArgs.class);
        } catch (Exception e) {
            return error("invalid_arguments");
        }
        if (args.productId() == null || args.productId() <= 0) {
            return error("invalid_arguments");
        }
        try {
            ProductResponse p = productService.getById(args.productId());
            return new ToolResult(true, toJson(p));
        } catch (ResourceNotFoundException e) {
            return error("product_not_found");
        } catch (RuntimeException e) {
            log.error("Tool execution failed", e);
            return error("internal_error");
        }
    }

    private ToolResult error(String code) {
        return new ToolResult(false, toJson(Map.of("error", code)));
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            return "{\"error\":\"internal_error\"}";
        }
    }
}
