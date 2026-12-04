package com.aigateway.ai_gateway.openai;

import com.aigateway.ai_gateway.openai.dto.OpenAiSearchResult;

import java.util.List;
import java.util.Map;

public interface OpenAiClient {
    OpenAiResult generate(List<ChatTurn> history);

    default OpenAiResult generate(String prompt) {
        return generate(List.of(new ChatTurn("user", prompt)));
    }

    String uploadFile(String filename, String contentType, byte[] content);   // returns OpenAI's file id

    void deleteFile(String openAiFileId);

    OpenAiSearchResult generateWithSearch(String prompt);

    OpenAiResult generateStructured(String systemPrompt, String userText,
                                    String schemaName, Map<String, Object> schema);

    OpenAiToolStep startWithTools(String prompt, List<ToolDefinition> tools);

    OpenAiToolStep continueWithTools(String previousResponseId, List<ToolOutput> outputs, List<ToolDefinition> tools);
}
