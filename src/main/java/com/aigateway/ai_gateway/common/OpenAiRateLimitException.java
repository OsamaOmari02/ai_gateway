package com.aigateway.ai_gateway.common;

public class OpenAiRateLimitException extends OpenAiException {
    public OpenAiRateLimitException(String message) {
        super(message);
    }
}
