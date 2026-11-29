package com.aigateway.ai_gateway.openai.dto;

import java.util.List;

public record OpenAiRequest(String model, List<InputMessage> input) {
    public record InputMessage(String role, String content) {
    }
}
