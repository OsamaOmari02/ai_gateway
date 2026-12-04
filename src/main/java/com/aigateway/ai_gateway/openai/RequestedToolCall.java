package com.aigateway.ai_gateway.openai;

public record RequestedToolCall(String callId, String name, String arguments) {
}
