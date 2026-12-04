package com.aigateway.ai_gateway.openai.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OpenAiResponse(String id, String model, String status, List<OutputItem> output, Usage usage) {

    public record OutputItem(String type, String id, String status, Action action, List<Content> content,
                             String name, String arguments,
                             @JsonProperty("call_id") String callId) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Action(String type, String query, List<String> queries) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Content(String type, String text, List<Annotation> annotations, String refusal) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Annotation(String type, String url, String title) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Usage(
            @JsonProperty("input_tokens") int inputTokens,
            @JsonProperty("output_tokens") int outputTokens) {
    }
}