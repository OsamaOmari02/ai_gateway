package com.aigateway.ai_gateway.conversation.dto;

import com.aigateway.ai_gateway.conversation.Message;
import com.aigateway.ai_gateway.conversation.MessageRole;

import java.time.Instant;

public record MessageResponseDto(
        Long id,
        MessageRole role,
        String content,
        Instant createdAt
) {
    public static MessageResponseDto from(Message message) {
        return new MessageResponseDto(message.getId(), message.getRole(), message.getContent(), message.getCreatedAt());
    }
}
