package com.aigateway.ai_gateway.openai.dto;

import com.aigateway.ai_gateway.openai.OpenAiResult;

import java.util.List;

public record OpenAiSearchResult(OpenAiResult result, List<ToolCallInfo> toolCalls, List<SourceInfo> sources) {
}