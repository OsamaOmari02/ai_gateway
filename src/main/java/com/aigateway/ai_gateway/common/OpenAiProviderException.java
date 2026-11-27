package com.aigateway.ai_gateway.common;

public class OpenAiProviderException extends OpenAiException{
    public OpenAiProviderException(String message) {
        super(message);
    }
    public OpenAiProviderException(String message, Throwable cause) {
        super(message, cause);
    }
}
