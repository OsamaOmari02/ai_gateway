package com.aigateway.ai_gateway.openai;

import com.aigateway.ai_gateway.common.OpenAiRefusalException;
import com.aigateway.ai_gateway.common.UsageDto;
import com.aigateway.ai_gateway.openai.dto.OpenAiSearchResult;
import com.aigateway.ai_gateway.openai.dto.SourceInfo;
import com.aigateway.ai_gateway.openai.dto.ToolCallInfo;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@Profile("fake")
public class FakeOpenAiClient implements OpenAiClient {

    @Override
    public OpenAiResult generate(List<ChatTurn> history) {
        ChatTurn last = history.getLast();
        return new OpenAiResult(
                "Fake reply to: " + last.content()
                        + " (history size " + history.size()
                        + ", files " + last.fileIds().size() + ")",
                "fake-model", new UsageDto(10, 20));
    }

    @Override
    public OpenAiSearchResult generateWithSearch(String prompt) {
        OpenAiResult result = new OpenAiResult("Fake answer to: " + prompt, "fake-model", new UsageDto(10, 20));
        boolean needsSearch = prompt.toLowerCase().contains("latest") || prompt.toLowerCase().contains("current");
        if (!needsSearch) {
            return new OpenAiSearchResult(result, List.of(), List.of());
        }
        return new OpenAiSearchResult(result,
                List.of(new ToolCallInfo("ws_fake_1", "web_search", "completed", prompt)),
                List.of(new SourceInfo("Fake Source", "https://example.com/article")));
    }

    @Override
    public String uploadFile(String filename, String contentType, byte[] content) {
        return "fake-file-" + UUID.randomUUID();
    }

    @Override
    public void deleteFile(String openAiFileId) {
    }

    @Override
    public OpenAiResult generateStructured(String systemPrompt, String userText,
                                           String schemaName, Map<String, Object> schema) {
        String t = userText.toLowerCase();
        if (t.contains("refuse")) {
            throw new OpenAiRefusalException("The model refused to process this text");
        }
        if (t.contains("weather")) {
            return new OpenAiResult("{\"name\":null,\"age\":null,\"city\":null}", "fake-model", new UsageDto(10, 20));
        }
        return new OpenAiResult("{\"name\":\"John Smith\",\"age\":32,\"city\":\"Amman\"}", "fake-model", new UsageDto(10, 20));
    }

    @Override
    public OpenAiToolStep startWithTools(String prompt, List<ToolDefinition> tools) {
        String p = prompt.toLowerCase();
        if (p.contains("loop")) {
            return fakeCall("resp_fake_loop", "{\"product_id\":123}");      // the only endless case
        }
        if (p.contains("bad")) {
            return fakeCall("resp_fake_1", "{\"product_id\":\"abc\"}");
        }
        Matcher m = Pattern.compile("\\d+").matcher(prompt);
        if (m.find()) {
            return fakeCall("resp_fake_1", "{\"product_id\":" + m.group() + "}");
        }
        return new OpenAiToolStep("resp_fake", "fake-model", "Fake answer: " + prompt, 10, 20, List.of());
    }

    @Override
    public OpenAiToolStep continueWithTools(String previousResponseId, List<ToolOutput> outputs,
                                            List<ToolDefinition> tools) {
        if (previousResponseId.equals("resp_fake_loop")) {
            return fakeCall("resp_fake_loop", "{\"product_id\":123}");      // keeps asking
        }
        return new OpenAiToolStep("resp_fake_done", "fake-model",
                "Fake answer using tool output: " + outputs.get(0).output(), 10, 20, List.of());
    }

    private OpenAiToolStep fakeCall(String responseId, String arguments) {
        return new OpenAiToolStep(responseId, "fake-model", null, 10, 20,
                List.of(new RequestedToolCall("call_fake_1", "get_product", arguments)));
    }

}
