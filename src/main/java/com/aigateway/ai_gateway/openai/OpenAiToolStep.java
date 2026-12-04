package com.aigateway.ai_gateway.openai;

import java.util.List;

public record OpenAiToolStep(String responseId, String model, String text,
                             int inputTokens, int outputTokens, List<RequestedToolCall> toolCalls) {
}