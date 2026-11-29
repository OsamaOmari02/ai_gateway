package com.aigateway.ai_gateway.openai;

import com.aigateway.ai_gateway.common.UsageDto;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Profile("fake")
public class FakeOpenAiClient implements OpenAiClient {

    @Override
    public OpenAiResult generate(List<ChatTurn> history) {
        String last = history.getLast().content();
        return new OpenAiResult("Fake reply to: " + last + " (history size " + history.size() + ")",
                "fake-model", new UsageDto(10, 20));
    }
}
