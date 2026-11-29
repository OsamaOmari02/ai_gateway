package com.aigateway.ai_gateway.conversation;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Conversation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @OneToMany(mappedBy = "conversation", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private final List<Message> messages = new ArrayList<>();

    @Column(nullable = false)
    private Instant createdAt;

    public Conversation(String title) {
        this.title = title;
        this.createdAt = Instant.now();
    }

    public void addMessage(Message message) {
        this.messages.add(message);
        message.setConversation(this);
    }

}
