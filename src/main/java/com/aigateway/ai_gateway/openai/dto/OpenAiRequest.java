package com.aigateway.ai_gateway.openai.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record OpenAiRequest(String model, List<?> input, List<?> tools, TextConfig text,
                            @JsonProperty("previous_response_id") String previousResponseId) {

    public OpenAiRequest(String model, List<?> input, List<?> tools) {
        this(model, input, tools, null, null);
    }

    public OpenAiRequest(String model, List<?> input, List<?> tools, TextConfig text) {
        this(model, input, tools, text, null);
    }

    public record InputMessage(String role, Object content) {
    }

    public record TextPart(String type, String text) {
    }

    public record FilePart(String type, @JsonProperty("file_id") String fileId) {
    }

    public record Tool(String type) {
    }

    public record FunctionTool(String type, String name, String description,
                               Map<String, Object> parameters, boolean strict) {
    }

    public record FunctionCallOutput(String type, @JsonProperty("call_id") String callId, String output) {
    }


    public record TextConfig(Format format) {
    }

    public record Format(String type, String name, boolean strict, Map<String, Object> schema) {
    }


}
