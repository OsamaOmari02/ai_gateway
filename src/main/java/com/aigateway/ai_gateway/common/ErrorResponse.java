package com.aigateway.ai_gateway.common;

import java.time.Instant;

public record ErrorResponse(Instant timestamp, int status, String error, String message, String path) {}