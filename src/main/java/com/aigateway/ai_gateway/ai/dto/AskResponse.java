package com.aigateway.ai_gateway.ai.dto;

import com.aigateway.ai_gateway.ai.RequestStatus;
import com.aigateway.ai_gateway.common.UsageDto;

import java.util.List;

public record AskResponse(Long id, RequestStatus status, String answer,
                          List<ToolUsageDto> toolCalls, String model, UsageDto usage) {
}