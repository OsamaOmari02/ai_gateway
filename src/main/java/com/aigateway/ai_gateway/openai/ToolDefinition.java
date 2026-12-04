package com.aigateway.ai_gateway.openai;

import java.util.Map;

public record ToolDefinition(String name, String description, Map<String, Object> parameters) {
}
