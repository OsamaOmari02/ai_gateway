package com.aigateway.ai_gateway.conversation.dto;

import com.aigateway.ai_gateway.conversation.Conversation;

import java.time.Instant;
import java.util.List;

public record ConversationResponseDto(Long id, String title, List<MessageResponseDto> messages, Instant createdAt) {
    public static ConversationResponseDto from(Conversation conversation) {
        return new ConversationResponseDto(conversation.getId(),
                conversation.getTitle(),
                conversation.getMessages().stream().map(MessageResponseDto::from).toList(),
                conversation.getCreatedAt()
        );
    }
}
