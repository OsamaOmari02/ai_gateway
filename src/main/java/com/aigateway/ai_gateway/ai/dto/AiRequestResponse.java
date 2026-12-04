package com.aigateway.ai_gateway.ai.dto;

import com.aigateway.ai_gateway.ai.AiRequest;
import com.aigateway.ai_gateway.ai.RequestStatus;

import java.time.Instant;

public record AiRequestResponse(
        Long id,
        String prompt,
        String model,
        RequestStatus status,
        String response,
        Integer inputTokens,
        Integer outputTokens,
        Instant createdAt,
        Instant completedAt,
        String errorMessage) {

    public static AiRequestResponse from(AiRequest r) {
        return new AiRequestResponse(
                r.getId(), r.getPrompt(), r.getModel(), r.getStatus(), r.getResponse(),
                r.getInputTokens(), r.getOutputTokens(),
                r.getCreatedAt(), r.getCompletedAt(), r.getErrorMessage());
    }
}