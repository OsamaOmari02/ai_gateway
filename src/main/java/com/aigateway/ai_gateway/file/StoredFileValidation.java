package com.aigateway.ai_gateway.file;

import java.util.Set;

public class StoredFileValidation {
    public static final long MAX_SIZE_BYTES = 10L * 1024 * 1024;

    public static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf",
            "text/plain",
            "text/markdown",
            "application/json",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"  // .docx
    );

    public static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "txt", "md", "json", "docx");

    public static String extensionOf(String filename) {
        if (filename == null) return "";
        int dot = filename.lastIndexOf('.');
        return dot < 0 ? "" : filename.substring(dot + 1).toLowerCase();
    }
}
