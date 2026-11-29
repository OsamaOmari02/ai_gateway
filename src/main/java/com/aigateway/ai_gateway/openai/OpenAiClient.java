package com.aigateway.ai_gateway.openai;

import java.util.List;

public interface OpenAiClient {
    OpenAiResult generate(List<ChatTurn> history);

    default OpenAiResult generate(String prompt) {
        return generate(List.of(new ChatTurn("user", prompt)));
    }
}
