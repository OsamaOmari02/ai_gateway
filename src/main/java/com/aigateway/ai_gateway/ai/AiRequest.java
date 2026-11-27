package com.aigateway.ai_gateway.ai;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)   // JPA needs it; nobody else should call it
public class AiRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String prompt;

    private String model;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus status;

    @Column(columnDefinition = "TEXT")
    private String response;

    private Integer inputTokens; // Integer is nullable
    private Integer outputTokens;

    @Column(nullable = false)
    private Instant createdAt;

    private Instant completedAt;

    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    public AiRequest(String prompt) {
        this.prompt = prompt;
        this.status = RequestStatus.PENDING;
        this.createdAt = Instant.now();
    }

    public void markProcessing() {
        this.status = RequestStatus.PROCESSING;
    }

    public void markCompleted(String response, String model, int inputTokens, int outputTokens) {
        this.status = RequestStatus.COMPLETED;
        this.response = response;
        this.model = model;
        this.inputTokens = inputTokens;
        this.outputTokens = outputTokens;
        this.completedAt = Instant.now();
    }

    public void markFailed(String errorMessage) {
        this.status = RequestStatus.FAILED;
        this.errorMessage = errorMessage;
        this.completedAt = Instant.now();
    }
}
