package com.aigateway.ai_gateway.ai.dto;

import com.aigateway.ai_gateway.ai.RequestStatus;
import com.aigateway.ai_gateway.common.UsageDto;

import java.util.List;

public record SearchResponse(Long id, RequestStatus status, String answer, boolean toolUsed,
                             List<SourceDto> sources, String model, UsageDto usage) {
    public record SourceDto(String title, String url) {
    }

}
