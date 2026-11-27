package com.aigateway.ai_gateway.openai;

import com.aigateway.ai_gateway.common.UsageDto;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("fake")
public class FakeOpenAiClient implements OpenAiClient{

    @Override
    public OpenAiResult generate(String prompt) {
        return new OpenAiResult("Fake answer to: " + prompt, "fake-model", new UsageDto(10, 20));
    }
}
