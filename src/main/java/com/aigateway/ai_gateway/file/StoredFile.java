package com.aigateway.ai_gateway.file;

import com.aigateway.ai_gateway.conversation.Conversation;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StoredFile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String originalName;
    private String contentType;
    private Long sizeBytes;
    private String openaiFileId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StoredFileStatus status;

    @ManyToMany(mappedBy = "files")
    private Set<Conversation> conversations = new HashSet<>();

    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    @Column(nullable = false)
    private Instant createdAt;


    public StoredFile(String originalName, String contentType, Long sizeBytes) {
        this.originalName = originalName;
        this.contentType = contentType;
        this.sizeBytes = sizeBytes;
        this.status = StoredFileStatus.UPLOADING;
        this.createdAt = Instant.now();
    }

    public void markReady(String openaiFileId) {
        this.status = StoredFileStatus.READY;
        this.openaiFileId = openaiFileId;
    }

    public void markFailed(String errorMessage) {
        this.status = StoredFileStatus.FAILED;
        this.errorMessage = errorMessage;
    }
}
