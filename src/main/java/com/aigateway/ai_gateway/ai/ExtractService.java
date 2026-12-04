package com.aigateway.ai_gateway.ai;

import com.aigateway.ai_gateway.ai.dto.PersonInfo;
import com.aigateway.ai_gateway.common.ExtractionFailedException;
import com.aigateway.ai_gateway.common.OpenAiException;
import com.aigateway.ai_gateway.common.OpenAiProviderException;
import com.aigateway.ai_gateway.openai.OpenAiClient;
import com.aigateway.ai_gateway.openai.OpenAiResult;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

@Service
public class ExtractService {

    private final AiRequestRecorder recorder;
    private final OpenAiClient openAiClient;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    private static final Map<String, Object> SCHEMA = Map.of(
            "type", "object",
            "properties", Map.of(
                    "name", Map.of("type", List.of("string", "null")),
                    "age", Map.of("type", List.of("integer", "null")),
                    "city", Map.of("type", List.of("string", "null"))),
            "required", List.of("name", "age", "city"),
            "additionalProperties", false);

    private static final String SYSTEM_PROMPT =
            "Extract the person's name, age and city from the user's text. "
                    + "Use null for anything that is not stated.";

    public ExtractService(AiRequestRecorder aiRequestRecorder, OpenAiClient openAiClient, ObjectMapper objectMapper, Validator validator) {
        this.recorder = aiRequestRecorder;
        this.openAiClient = openAiClient;
        this.objectMapper = objectMapper;
        this.validator = validator;
    }

    public PersonInfo extract(String text) {
        Long id = recorder.createPending(text);
        recorder.markProcessing(id);
        try {
            OpenAiResult result = openAiClient.generateStructured(SYSTEM_PROMPT, text, "person_info", SCHEMA);
            PersonInfo info = parse(result.text());
            validate(info);
            recorder.markCompleted(id, result);
            return info;
        } catch (RuntimeException e) {
            boolean safe = e instanceof OpenAiException || e instanceof ExtractionFailedException;
            recorder.markFailed(id, safe ? e.getMessage() : "Unexpected error");
            throw e;
        }
    }

    private PersonInfo parse(String json) {
        try {
            return objectMapper.readValue(json, PersonInfo.class);
        } catch (Exception e) {
            throw new OpenAiProviderException("OpenAI returned data that is not valid JSON");
        }
    }

    private void validate(PersonInfo info) {
        if (!validator.validate(info).isEmpty()) {
            throw new ExtractionFailedException("Could not extract the required fields from the text");
        }
    }

}
