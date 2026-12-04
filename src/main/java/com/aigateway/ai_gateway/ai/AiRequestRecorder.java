package com.aigateway.ai_gateway.ai;

import com.aigateway.ai_gateway.common.ResourceNotFoundException;
import com.aigateway.ai_gateway.openai.OpenAiResult;
import com.aigateway.ai_gateway.openai.dto.OpenAiSearchResult;
import com.aigateway.ai_gateway.openai.dto.ToolCallInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class AiRequestRecorder {
    private final AiRequestRepository aiRequestRepository;
    private final ToolCallRepository toolCallRepository;

    public AiRequestRecorder(AiRequestRepository aiRequestRepository, ToolCallRepository toolCallRepository) {
        this.aiRequestRepository = aiRequestRepository;
        this.toolCallRepository = toolCallRepository;
    }

    @Transactional
    public Long createPending(String prompt) {
        AiRequest savedRequest = aiRequestRepository.save(new AiRequest(prompt));
        return savedRequest.getId();
    }

    @Transactional
    public void markProcessing(Long id) {
        find(id).markProcessing();
    }

    @Transactional
    public void markCompleted(Long id, OpenAiResult result) {
        complete(find(id), result);
    }

    @Transactional
    public void markCompleted(Long id, OpenAiSearchResult search) {
        AiRequest request = find(id);
        complete(request, search.result());
        for (ToolCallInfo info : search.toolCalls()) {
            toolCallRepository.save(new ToolCall(request, info));
        }
    }

    @Transactional
    public void markCompleted(Long id, OpenAiResult result, List<ToolCallInfo> toolCalls) {
        AiRequest request = find(id);
        complete(request, result);
        for (ToolCallInfo toolCallInfo : toolCalls) {
            toolCallRepository.save(new ToolCall(request, toolCallInfo));
        }
    }

    private void complete(AiRequest request, OpenAiResult r) {
        request.markCompleted(r.text(), r.model(), r.usageDto().inputTokens(), r.usageDto().outputTokens());
    }

    @Transactional
    public void markFailed(Long id, String message) {
        find(id).markFailed(message);
    }

    @Transactional
    public int failInterrupted(Instant before) {
        List<AiRequest> stuck = aiRequestRepository.findByStatusInAndCreatedAtBefore(
                List.of(RequestStatus.PENDING, RequestStatus.PROCESSING), before);
        stuck.forEach(r -> r.markFailed("Interrupted by server restart"));
        return stuck.size();
    }

    private AiRequest find(Long id) {
        return aiRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AI request " + id + " not found"));
    }
}
