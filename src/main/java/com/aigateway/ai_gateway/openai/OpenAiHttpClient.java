package com.aigateway.ai_gateway.openai;

import com.aigateway.ai_gateway.common.*;
import com.aigateway.ai_gateway.config.OpenAiProperties;
import com.aigateway.ai_gateway.openai.dto.*;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Profile("!fake")
public class OpenAiHttpClient implements OpenAiClient {

    private final RestClient restClient;
    private final OpenAiProperties props;

    public OpenAiHttpClient(RestClient openAiRestClient, OpenAiProperties props) {
        this.restClient = openAiRestClient;
        this.props = props;
    }

    @Override
    public OpenAiResult generate(List<ChatTurn> history) {
        List<OpenAiRequest.InputMessage> input = history.stream()
                .map(this::toInputMessage)
                .toList();
        return toResult(send(new OpenAiRequest(props.model(), input, null)));
    }

    @Override
    public OpenAiSearchResult generateWithSearch(String prompt) {
        List<OpenAiRequest.InputMessage> input =
                List.of(new OpenAiRequest.InputMessage("user", prompt));
        List<OpenAiRequest.Tool> tools = List.of(new OpenAiRequest.Tool("web_search"));

        OpenAiResponse res = send(new OpenAiRequest(props.model(), input, tools));

        return new OpenAiSearchResult(toResult(res), extractToolCalls(res), extractSources(res));
    }

    @Override
    public String uploadFile(String filename, String contentType, byte[] content) {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("purpose", "user_data");
        body.add("file", new ByteArrayResource(content) {
            @Override
            public String getFilename() {
                return filename;          // without this the part has no filename and OpenAI rejects it
            }
        });
        try {
            OpenAiFileResponse res = restClient.post()
                    .uri("/files")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(body)
                    .retrieve()
                    .body(OpenAiFileResponse.class);

            if (res == null || res.id() == null) {
                throw new OpenAiProviderException("OpenAI returned no file id");
            }
            return res.id();
        } catch (RestClientResponseException | ResourceAccessException e) {
            throw translate(e);
        }
    }

    @Override
    public void deleteFile(String openAiFileId) {
        try {
            restClient.delete()
                    .uri("/files/{id}", openAiFileId)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 404) {
                return;                   // already gone on OpenAI's side, so treat it as deleted
            }
            throw translate(e);
        } catch (ResourceAccessException e) {
            throw translate(e);
        }
    }

    @Override
    public OpenAiResult generateStructured(String systemPrompt, String userText,
                                           String schemaName, Map<String, Object> schema) {
        List<OpenAiRequest.InputMessage> input = List.of(
                new OpenAiRequest.InputMessage("system", systemPrompt),
                new OpenAiRequest.InputMessage("user", userText));

        OpenAiRequest.TextConfig text = new OpenAiRequest.TextConfig(
                new OpenAiRequest.Format("json_schema", schemaName, true, schema));

        OpenAiResponse res = send(new OpenAiRequest(props.model(), input, null, text));

        if (findRefusal(res) != null) {
            throw new OpenAiRefusalException("The model refused to process this text");
        }
        if ("incomplete".equals(res.status())) {
            throw new OpenAiProviderException("OpenAI response was incomplete");
        }
        return toResult(res);
    }

    @Override
    public OpenAiToolStep startWithTools(String prompt, List<ToolDefinition> tools) {
        String TOOL_SYSTEM_PROMPT = "You are a product assistant. Use the get_product tool to look up product information. If the tool returns an error, say so. Never guess prices.";
        List<OpenAiRequest.InputMessage> input = List.of(
                new OpenAiRequest.InputMessage("system", TOOL_SYSTEM_PROMPT),
                new OpenAiRequest.InputMessage("user", prompt));
        return toStep(send(new OpenAiRequest(props.model(), input, toFunctionTools(tools))));
    }

    @Override
    public OpenAiToolStep continueWithTools(String previousResponseId, List<ToolOutput> outputs,
                                            List<ToolDefinition> tools) {
        List<OpenAiRequest.FunctionCallOutput> input = outputs.stream()
                .map(o -> new OpenAiRequest.FunctionCallOutput("function_call_output", o.callId(), o.output()))
                .toList();
        return toStep(send(new OpenAiRequest(props.model(), input, toFunctionTools(tools), null, previousResponseId)));
    }

    private List<OpenAiRequest.FunctionTool> toFunctionTools(List<ToolDefinition> tools) {
        return tools.stream()
                .map(t -> new OpenAiRequest.FunctionTool("function", t.name(), t.description(), t.parameters(), true))
                .toList();
    }

    private OpenAiToolStep toStep(OpenAiResponse res) {
        List<RequestedToolCall> calls = res.output().stream()
                .filter(o -> "function_call".equals(o.type()))
                .map(o -> new RequestedToolCall(o.callId(), o.name(), o.arguments()))
                .toList();

        if (!calls.isEmpty()) {
            int in = res.usage() != null ? res.usage().inputTokens() : 0;
            int out = res.usage() != null ? res.usage().outputTokens() : 0;
            return new OpenAiToolStep(res.id(), res.model(), null, in, out, calls);
        }
        OpenAiResult result = toResult(res);
        return new OpenAiToolStep(res.id(), result.model(), result.text(),
                result.usageDto().inputTokens(), result.usageDto().outputTokens(), List.of());
    }

    private String findRefusal(OpenAiResponse res) {
        return res.output().stream()
                .filter(o -> "message".equals(o.type()) && o.content() != null)
                .flatMap(o -> o.content().stream())
                .filter(c -> "refusal".equals(c.type()))
                .map(OpenAiResponse.Content::refusal)
                .findFirst()
                .orElse(null);
    }

    private OpenAiResponse send(OpenAiRequest request) {
        try {
            OpenAiResponse res = restClient.post()
                    .uri("/responses")
                    .body(request)
                    .retrieve()
                    .body(OpenAiResponse.class);

            if (res == null || res.output() == null) {
                throw new OpenAiProviderException("OpenAI returned an empty response");
            }
            return res;
        } catch (RestClientResponseException | ResourceAccessException e) {
            throw translate(e);
        }
    }

    private OpenAiResult toResult(OpenAiResponse res) {
        String text = res.output().stream()
                .filter(o -> "message".equals(o.type()) && o.content() != null)
                .flatMap(o -> o.content().stream())
                .filter(c -> "output_text".equals(c.type()))
                .map(OpenAiResponse.Content::text)
                .collect(Collectors.joining());

        if (text.isBlank()) {
            throw new OpenAiProviderException("OpenAI returned no text");
        }

        int in = res.usage() != null ? res.usage().inputTokens() : 0;
        int out = res.usage() != null ? res.usage().outputTokens() : 0;
        return new OpenAiResult(text, res.model(), new UsageDto(in, out));
    }

    private List<ToolCallInfo> extractToolCalls(OpenAiResponse res) {
        return res.output().stream()
                .filter(o -> "web_search_call".equals(o.type()))
                .map(o -> new ToolCallInfo(o.id(), "web_search", o.status(), queryOf(o.action())))
                .toList();
    }

    private String queryOf(OpenAiResponse.Action action) {
        if (action == null) {
            return null;
        }
        if (action.query() != null) {
            return action.query();
        }
        if (action.queries() != null && !action.queries().isEmpty()) {
            return String.join("; ", action.queries());
        }
        return null;                       // the provider doesn't always include the input
    }

    private List<SourceInfo> extractSources(OpenAiResponse res) {
        Map<String, SourceInfo> byUrl = new LinkedHashMap<>();   // keeps order, dedupes by URL

        res.output().stream()
                .filter(o -> "message".equals(o.type()) && o.content() != null)
                .flatMap(o -> o.content().stream())
                .filter(c -> c.annotations() != null)
                .flatMap(c -> c.annotations().stream())
                .filter(a -> "url_citation".equals(a.type()) && a.url() != null)
                .forEach(a -> byUrl.putIfAbsent(a.url(), new SourceInfo(a.title(), a.url())));

        return List.copyOf(byUrl.values());
    }

    private OpenAiException translate(RestClientException e) {
        if (e instanceof RestClientResponseException r) {
            int status = r.getStatusCode().value();
            String body = r.getResponseBodyAsString();
            if (status == 429 && body.contains("insufficient_quota")) {
                return new OpenAiQuotaException("OpenAI has no credits left");
            }
            if (status == 429) {
                return new OpenAiRateLimitException("OpenAI rate limit hit");
            }
            return new OpenAiProviderException("OpenAI returned HTTP " + status, r);
        }
        if (e.getCause() instanceof SocketTimeoutException) {
            return new OpenAiTimeoutException("OpenAI request timed out", e);
        }
        return new OpenAiProviderException("Could not reach OpenAI", e);
    }

    private OpenAiRequest.InputMessage toInputMessage(ChatTurn turn) {
        if (turn.fileIds().isEmpty()) {
            return new OpenAiRequest.InputMessage(turn.role(), turn.content());
        }
        List<Object> parts = new ArrayList<>();
        for (String fileId : turn.fileIds()) {
            parts.add(new OpenAiRequest.FilePart("input_file", fileId));
        }
        parts.add(new OpenAiRequest.TextPart("input_text", turn.content()));
        return new OpenAiRequest.InputMessage(turn.role(), parts);
    }
}
