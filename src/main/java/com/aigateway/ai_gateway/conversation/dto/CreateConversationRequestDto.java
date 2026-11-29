package com.aigateway.ai_gateway.conversation.dto;

import jakarta.validation.constraints.Size;

public record CreateConversationRequestDto(@Size(max = 255) String title) {
}
