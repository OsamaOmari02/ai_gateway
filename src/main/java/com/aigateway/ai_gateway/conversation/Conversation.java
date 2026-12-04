package com.aigateway.ai_gateway.conversation;

import com.aigateway.ai_gateway.file.StoredFile;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
    private List<Message> messages = new ArrayList<>();

    @ManyToMany
    @JoinTable(name = "conversation_file",
            joinColumns = @JoinColumn(name = "conversation_id"),
            inverseJoinColumns = @JoinColumn(name = "file_id"))
    private Set<StoredFile> files = new HashSet<>();

    @Column(nullable = false)
    private Instant createdAt;

    public Conversation(String title) {
        this.title = title;
        this.createdAt = Instant.now();
    }

    public void detachFile(StoredFile storedFile) {
        files.remove(storedFile);
        storedFile.getConversations().remove(this);
    }

}
