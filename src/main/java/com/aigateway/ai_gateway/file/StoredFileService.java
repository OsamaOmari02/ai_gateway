package com.aigateway.ai_gateway.file;

import com.aigateway.ai_gateway.common.InvalidFileException;
import com.aigateway.ai_gateway.common.OpenAiException;
import com.aigateway.ai_gateway.common.PageResponse;
import com.aigateway.ai_gateway.common.ResourceNotFoundException;
import com.aigateway.ai_gateway.file.dto.StoredFileResponseDto;
import com.aigateway.ai_gateway.openai.OpenAiClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class StoredFileService {
    private final StoredFileRepository storedFileRepository;
    private final StoredFileRecorder recorder;
    private final OpenAiClient openAiClient;

    public StoredFileService(StoredFileRepository storedFileRepository,
                             StoredFileRecorder recorder,
                             OpenAiClient openAiClient) {
        this.storedFileRepository = storedFileRepository;
        this.recorder = recorder;
        this.openAiClient = openAiClient;
    }

    // no @Transactional: the OpenAI upload must not hold a DB connection
    public StoredFileResponseDto uploadFile(MultipartFile file) {
        validate(file);
        String name = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename();
        Long id = recorder.createUploading(name, file.getContentType(), file.getSize());
        try {
            String openAiFileId = openAiClient.uploadFile(name, file.getContentType(), file.getBytes());
            return recorder.markReady(id, openAiFileId);
        } catch (IOException e) {
            recorder.markFailed(id, "Could not read uploaded file");
            throw new InvalidFileException("Could not read uploaded file");
        } catch (RuntimeException e) {
            String message = e instanceof OpenAiException ? e.getMessage() : "Unexpected error";
            recorder.markFailed(id, message);
            throw e;
        }
    }

    public PageResponse<StoredFileResponseDto> getFiles(StoredFileStatus status, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.clamp(size, 1, 50);
        PageRequest pageRequest = PageRequest.of(safePage, safeSize, Sort.by("createdAt").descending());

        Page<StoredFile> result = status == null
                ? storedFileRepository.findAll(pageRequest)
                : storedFileRepository.findByStatus(status, pageRequest);

        return PageResponse.from(result.map(StoredFileResponseDto::from));
    }

    public StoredFileResponseDto getFileById(Long id) {
        return storedFileRepository.findById(id)
                .map(StoredFileResponseDto::from)
                .orElseThrow(() -> new ResourceNotFoundException("File " + id + " not found"));
    }

    public void delete(Long id) {
        StoredFile file = storedFileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("File " + id + " not found"));
        if (file.getOpenaiFileId() != null) {
            openAiClient.deleteFile(file.getOpenaiFileId());
        }
        recorder.delete(id);
    }

    private void validate(MultipartFile file) {

        if (file.isEmpty()) {
            throw new InvalidFileException("File is empty");
        }
        if (file.getSize() > StoredFileValidation.MAX_SIZE_BYTES) {
            throw new InvalidFileException("File is too large");
        }
        String type = file.getContentType();
        if (type != null) {
            type = type.split(";")[0].trim().toLowerCase();      // drops "; charset=UTF-8"
        }
        String extension = StoredFileValidation.extensionOf(file.getOriginalFilename());

        if (type == null || !StoredFileValidation.ALLOWED_CONTENT_TYPES.contains(type)
                || !StoredFileValidation.ALLOWED_EXTENSIONS.contains(extension)) {
            throw new InvalidFileException("File type not allowed");
        }
    }
}
