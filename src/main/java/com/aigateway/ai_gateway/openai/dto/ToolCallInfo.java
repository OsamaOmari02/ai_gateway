package com.aigateway.ai_gateway.openai.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ToolCallInfo(String providerCallId, String toolType, String status, String input) {
}

