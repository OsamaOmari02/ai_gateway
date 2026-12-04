package com.aigateway.ai_gateway.file;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StoredFileRepository extends JpaRepository<StoredFile, Long> {
    Page<StoredFile> findByStatus(StoredFileStatus status, Pageable pageable);

    List<StoredFile> findByStatus(StoredFileStatus status);
}
