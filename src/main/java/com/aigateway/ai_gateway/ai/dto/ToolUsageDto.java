package com.aigateway.ai_gateway.ai.dto;

import com.aigateway.ai_gateway.openai.dto.ToolCallInfo;

public record ToolUsageDto(String name, String arguments, String status) {
    public static ToolUsageDto from(ToolCallInfo info) {
        return new ToolUsageDto(info.toolType().replaceFirst("^function:", ""),
                info.input(), info.status());
    }
}
