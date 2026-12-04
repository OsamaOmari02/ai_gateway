package com.aigateway.ai_gateway.openai;

import com.aigateway.ai_gateway.common.UsageDto;

public record OpenAiResult(String text, String model, UsageDto usageDto) {
}
