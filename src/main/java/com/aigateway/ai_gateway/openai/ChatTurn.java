package com.aigateway.ai_gateway.openai;

import java.util.List;

public record ChatTurn(String role, String content, List<String> fileIds) {
    public ChatTurn {
        fileIds = fileIds == null ? List.of() : List.copyOf(fileIds);
    }

    public ChatTurn(String role, String content) {      // keeps old call sites compiling
        this(role, content, List.of());
    }
}