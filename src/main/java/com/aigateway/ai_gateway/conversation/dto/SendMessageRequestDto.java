package com.aigateway.ai_gateway.conversation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SendMessageRequestDto(@NotBlank @Size(max = 4000) String content) {
}
