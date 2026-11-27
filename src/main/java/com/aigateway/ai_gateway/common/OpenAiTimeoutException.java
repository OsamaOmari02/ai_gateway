package com.aigateway.ai_gateway.common;

public class OpenAiTimeoutException extends OpenAiException {
    public OpenAiTimeoutException(String message,Throwable cause) {
        super(message,cause);
    }
}
