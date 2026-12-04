package com.aigateway.ai_gateway.ai;

import com.aigateway.ai_gateway.openai.dto.ToolCallInfo;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ToolCall {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private AiRequest aiRequest;

    private String toolType;

    private String status;

    @Column(columnDefinition = "TEXT")
    private String input;

    private String providerCallId;

    @Column(nullable = false)
    private Instant createdAt;

    public ToolCall(AiRequest aiRequest, ToolCallInfo toolCallInfo) {
        this.aiRequest = aiRequest;
        this.toolType = toolCallInfo.toolType();
        this.status = toolCallInfo.status();
        this.input = toolCallInfo.input();
        this.providerCallId = toolCallInfo.providerCallId();
        this.createdAt = Instant.now();
    }

}
