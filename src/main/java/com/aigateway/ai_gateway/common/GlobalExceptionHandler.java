package com.aigateway.ai_gateway.common;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import java.time.Instant;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e,
                                                          HttpServletRequest request) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + " " + f.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return build(HttpStatus.BAD_REQUEST, message, request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleMalformedJson(HttpMessageNotReadableException e,
                                                             HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "Malformed JSON request", request);
    }

    @ExceptionHandler(OpenAiRateLimitException.class)
    public ResponseEntity<ErrorResponse> handleRateLimit(OpenAiRateLimitException e,
                                                         HttpServletRequest request) {
        log.warn("OpenAI rate limit: {}", e.getMessage());
        return build(HttpStatus.TOO_MANY_REQUESTS,
                "AI provider is busy, try again later", request);
    }

    @ExceptionHandler(OpenAiQuotaException.class)
    public ResponseEntity<ErrorResponse> handleQuota(OpenAiQuotaException e,
                                                     HttpServletRequest request) {
        log.error("OpenAI quota exhausted: {}", e.getMessage());
        return build(HttpStatus.SERVICE_UNAVAILABLE,
                "AI service is temporarily unavailable", request);
    }

    @ExceptionHandler(OpenAiTimeoutException.class)
    public ResponseEntity<ErrorResponse> handleTimeout(OpenAiTimeoutException e,
                                                       HttpServletRequest request) {
        log.warn("OpenAI timeout: {}", e.getMessage());
        return build(HttpStatus.GATEWAY_TIMEOUT, "AI provider timed out", request);
    }

    @ExceptionHandler(OpenAiProviderException.class)
    public ResponseEntity<ErrorResponse> handleProvider(OpenAiProviderException e,
                                                        HttpServletRequest request) {
        log.error("OpenAI provider error: {}", e.getMessage());
        return build(HttpStatus.BAD_GATEWAY, "AI provider error", request);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException e,
                                                        HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, e.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException e,
                                                            HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "Invalid value for '" + e.getName() + "'", request);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleTooLarge(MaxUploadSizeExceededException e,
                                                        HttpServletRequest request) {
        return build(HttpStatus.CONTENT_TOO_LARGE, "File is too large", request);
    }

    @ExceptionHandler({MissingServletRequestPartException.class,
            MissingServletRequestParameterException.class})
    public ResponseEntity<ErrorResponse> handleMissingPart(Exception e, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "A 'file' part is required", request);
    }

    @ExceptionHandler(
            InvalidFileException.class)
    public ResponseEntity<ErrorResponse> handleInvalidFile(Exception e, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, e.getMessage(), request);
    }

    @ExceptionHandler(OpenAiRefusalException.class)
    public ResponseEntity<ErrorResponse> handleRefusal(OpenAiRefusalException e, HttpServletRequest request) {
        return build(HttpStatus.UNPROCESSABLE_CONTENT, "The model refused to process this text", request);
    }

    @ExceptionHandler(ExtractionFailedException.class)
    public ResponseEntity<ErrorResponse> handleExtractionFailed(ExtractionFailedException e, HttpServletRequest request) {
        return build(HttpStatus.UNPROCESSABLE_CONTENT, e.getMessage(), request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception e,
                                                          HttpServletRequest request) {
        log.error("Unexpected error", e);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error", request);
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message,
                                                HttpServletRequest request) {
        ErrorResponse body = new ErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI());
        return ResponseEntity.status(status).body(body);
    }
}