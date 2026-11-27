package com.aigateway.ai_gateway.common;

public abstract class OpenAiException extends RuntimeException {
    protected OpenAiException(String message) {
        super(message);
    }

    protected OpenAiException(String message, Throwable cause) {
        super(message, cause);
    }
}