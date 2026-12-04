package com.aigateway.ai_gateway.ai.dto;

import com.aigateway.ai_gateway.ai.RequestStatus;
import com.aigateway.ai_gateway.common.UsageDto;

public record GenerateResponse(RequestStatus status, String response, String model, UsageDto usage) {
}
