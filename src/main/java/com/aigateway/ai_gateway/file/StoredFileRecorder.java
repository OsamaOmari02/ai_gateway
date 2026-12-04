package com.aigateway.ai_gateway.file;

import com.aigateway.ai_gateway.common.ResourceNotFoundException;
import com.aigateway.ai_gateway.conversation.Conversation;
import com.aigateway.ai_gateway.file.dto.StoredFileResponseDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class StoredFileRecorder {
    private final StoredFileRepository storedFileRepository;

    public StoredFileRecorder(StoredFileRepository storedFileRepository) {
        this.storedFileRepository = storedFileRepository;
    }

    @Transactional
    public Long createUploading(String name, String type, Long size) {
        return storedFileRepository.save(new StoredFile(name, type, size)).getId();
    }

    @Transactional
    public StoredFileResponseDto markReady(Long id, String openaiFileId) {
        StoredFile file = find(id);
        file.markReady(openaiFileId);
        return StoredFileResponseDto.from(file);
    }

    @Transactional
    public void markFailed(Long id, String message) {
        find(id).markFailed(message);
    }

    @Transactional
    public void delete(Long id) {
        StoredFile file = find(id);
        for (Conversation c : new ArrayList<>(file.getConversations())) {
            c.detachFile(file);          // remove join-table rows first
        }
        storedFileRepository.delete(file);
    }

    @Transactional
    public int failInterrupted() {
        List<StoredFile> stuck = storedFileRepository.findByStatus(StoredFileStatus.UPLOADING);
        stuck.forEach(f -> f.markFailed("Interrupted by server restart"));
        return stuck.size();
    }

    private StoredFile find(Long id) {
        return storedFileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("File " + id + " not found"));
    }

}
