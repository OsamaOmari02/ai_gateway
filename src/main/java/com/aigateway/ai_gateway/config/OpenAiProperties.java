package com.aigateway.ai_gateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "openai")
@EnableConfigurationProperties
public record OpenAiProperties(String apiKey,String baseUrl, String model, Duration timeout) {
}
