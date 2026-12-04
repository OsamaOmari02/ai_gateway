package com.aigateway.ai_gateway.file;

import com.aigateway.ai_gateway.common.PageResponse;
import com.aigateway.ai_gateway.file.dto.StoredFileResponseDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/ai")
public class StoredFileController {

    private final StoredFileService storedFileService;

    public StoredFileController(StoredFileService storedFileService) {
        this.storedFileService = storedFileService;
    }

    @PostMapping(value = "/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public StoredFileResponseDto uploadFile(@RequestParam("file") MultipartFile file) {
        return storedFileService.uploadFile(file);
    }

    @GetMapping("/files")
    public PageResponse<StoredFileResponseDto> getFiles(@RequestParam(required = false) StoredFileStatus status,
                                                        @RequestParam(defaultValue = "0") int page,
                                                        @RequestParam(defaultValue = "10") int size) {
        return storedFileService.getFiles(status, page, size);
    }

    @GetMapping("/files/{id}")
    public StoredFileResponseDto getFileById(@PathVariable Long id) {
        return storedFileService.getFileById(id);
    }

    @DeleteMapping("/files/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        storedFileService.delete(id);
    }


}

