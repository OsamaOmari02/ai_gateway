package com.aigateway.ai_gateway.ai;

import com.aigateway.ai_gateway.ai.dto.AskResponse;
import com.aigateway.ai_gateway.ai.dto.ToolUsageDto;
import com.aigateway.ai_gateway.common.OpenAiException;
import com.aigateway.ai_gateway.common.OpenAiProviderException;
import com.aigateway.ai_gateway.common.UsageDto;
import com.aigateway.ai_gateway.openai.*;
import com.aigateway.ai_gateway.openai.dto.ToolCallInfo;
import com.aigateway.ai_gateway.product.ProductToolExecutor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AskService {

    private final AiRequestRecorder recorder;
    private final OpenAiClient openAiClient;
    private final ProductToolExecutor toolExecutor;

    private static final int MAX_TOOL_ROUNDS = 5;
    private static final List<ToolDefinition> TOOLS = List.of(ProductToolExecutor.GET_PRODUCT);

    public AskService(AiRequestRecorder recorder, OpenAiClient openAiClient, ProductToolExecutor toolExecutor) {
        this.recorder = recorder;
        this.openAiClient = openAiClient;
        this.toolExecutor = toolExecutor;
    }

    public AskResponse ask(String prompt) {
        Long id = recorder.createPending(prompt);
        recorder.markProcessing(id);
        try {
            List<ToolCallInfo> executed = new ArrayList<>();
            int inputTokens = 0, outputTokens = 0, rounds = 0;

            OpenAiToolStep step = openAiClient.startWithTools(prompt, TOOLS);
            while (!step.toolCalls().isEmpty()) {
                if (++rounds > MAX_TOOL_ROUNDS) {
                    throw new OpenAiProviderException("Model exceeded the maximum number of tool rounds");
                }
                inputTokens += step.inputTokens();
                outputTokens += step.outputTokens();

                List<ToolOutput> outputs = new ArrayList<>();
                for (RequestedToolCall call : step.toolCalls()) {
                    ProductToolExecutor.ToolResult r = toolExecutor.execute(call);
                    executed.add(new ToolCallInfo(call.callId(), "function:" + call.name(),
                            r.ok() ? "completed" : "failed", call.arguments()));
                    outputs.add(new ToolOutput(call.callId(), r.json()));
                }
                step = openAiClient.continueWithTools(step.responseId(), outputs, TOOLS);
            }
            inputTokens += step.inputTokens();
            outputTokens += step.outputTokens();

            OpenAiResult result = new OpenAiResult(step.text(), step.model(), new UsageDto(inputTokens, outputTokens));
            recorder.markCompleted(id, result, executed);
            return new AskResponse(id, RequestStatus.COMPLETED, result.text(), executed.stream().map(ToolUsageDto::from).toList(), result.model(), result.usageDto());
        } catch (RuntimeException e) {
            String message = e instanceof OpenAiException ? e.getMessage() : "Unexpected error";
            recorder.markFailed(id, message);
            throw e;
        }
    }
}
