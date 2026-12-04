package com.aigateway.ai_gateway.ai.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PersonInfo(
        @NotBlank String name,
        @NotNull @Min(0) @Max(100) Integer age,
        @NotBlank String city) {
}
