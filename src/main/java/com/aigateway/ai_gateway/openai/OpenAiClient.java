package com.aigateway.ai_gateway.openai;

public interface OpenAiClient {
    OpenAiResult generate(String prompt);
}
