package com.aigateway.ai_gateway.file.dto;

import com.aigateway.ai_gateway.file.StoredFile;
import com.aigateway.ai_gateway.file.StoredFileStatus;

import java.time.Instant;


public record StoredFileResponseDto(Long id, String originalName, String contentType, Long sizeBytes,
                                    StoredFileStatus status, Instant createdAt) {
    public static StoredFileResponseDto from(StoredFile storedFile) {
        return new StoredFileResponseDto(storedFile.getId(), storedFile.getOriginalName(), storedFile.getContentType(), storedFile.getSizeBytes(), storedFile.getStatus(), storedFile.getCreatedAt());
    }
}
