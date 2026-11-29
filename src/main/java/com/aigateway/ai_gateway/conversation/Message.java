package com.aigateway.ai_gateway.conversation;

import com.aigateway.ai_gateway.ai.RequestStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private MessageRole role;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    @Enumerated(EnumType.STRING)
    private RequestStatus status;

    private String model;
    private Integer inputTokens; // Integer is nullable
    private Integer outputTokens;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conversation_id", nullable = false)
    private Conversation conversation;

    private Message(MessageRole role, String content) {
        this.role = role;
        this.content = content;
        this.createdAt = Instant.now();
    }

    public static Message user(String content) {
        Message m = new Message(MessageRole.USER, content);
        m.status = RequestStatus.PROCESSING;
        return m;
    }

    public static Message assistant(String content, String model, int inputTokens, int outputTokens) {
        Message m = new Message(MessageRole.ASSISTANT, content);
        m.status = RequestStatus.COMPLETED;
        m.model = model;
        m.inputTokens = inputTokens;
        m.outputTokens = outputTokens;
        return m;
    }

    public void markCompleted() {          // for user messages
        this.status = RequestStatus.COMPLETED;
    }

    public void markFailed(String errorMessage) {
        this.status = RequestStatus.FAILED;
        this.errorMessage = errorMessage;
    }
}
