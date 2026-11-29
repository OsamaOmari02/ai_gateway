package com.aigateway.ai_gateway.openai;

import com.aigateway.ai_gateway.common.*;
import com.aigateway.ai_gateway.config.OpenAiProperties;
import com.aigateway.ai_gateway.openai.dto.OpenAiRequest;
import com.aigateway.ai_gateway.openai.dto.OpenAiResponse;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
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
        try {
            List<OpenAiRequest.InputMessage> input = history.stream()
                    .map(t -> new OpenAiRequest.InputMessage(t.role(), t.content()))
                    .toList();
            OpenAiRequest request = new OpenAiRequest(props.model(), input);

            OpenAiResponse res = restClient.post()
                    .uri("/responses")
                    .body(request)
                    .retrieve()
                    .body(OpenAiResponse.class);

            if (res == null || res.output() == null) {
                throw new OpenAiProviderException("OpenAI returned an empty response");
            }
            String text = res.output().stream()
                    .filter(o -> "message".equals(o.type()) && o.content() != null)
                    .flatMap(o -> o.content().stream())
                    .filter(c -> "output_text".equals(c.type()))
                    .map(OpenAiResponse.Content::text)
                    .collect(Collectors.joining());

            if (text.isBlank()) {
                throw new OpenAiProviderException("OpenAI returned no text");
            }

            int inputTokens = res.usage() != null ? res.usage().inputTokens() : 0;
            int outputTokens = res.usage() != null ? res.usage().outputTokens() : 0;

            return new OpenAiResult(text, res.model(), new UsageDto(inputTokens, outputTokens));
        } catch (RestClientResponseException e) {
            int status = e.getStatusCode().value();
            String body = e.getResponseBodyAsString();
            if (status == 429 && body.contains("insufficient_quota")) {
                throw new OpenAiQuotaException("OpenAI has no credits left");
            }
            if (status == 429) {
                throw new OpenAiRateLimitException("OpenAI rate limit hit");
            }
            throw new OpenAiProviderException("OpenAI returned HTTP " + status, e);
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof java.net.SocketTimeoutException) {
                throw new OpenAiTimeoutException("OpenAI request timed out", e);
            }
            throw new OpenAiProviderException("Could not reach OpenAI", e);
        }
    }
}
