package com.aigateway.ai_gateway.ai;

import com.aigateway.ai_gateway.common.ResourceNotFoundException;
import com.aigateway.ai_gateway.openai.OpenAiResult;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class AiRequestRecorder {
    private final AiRequestRepository aiRequestRepository;

    public AiRequestRecorder(AiRequestRepository aiRequestRepository) {
        this.aiRequestRepository = aiRequestRepository;
    }

    @Transactional
    public Long createPending(String prompt){
        AiRequest savedRequest = aiRequestRepository.save(new AiRequest(prompt));
        return savedRequest.getId();
    }

    @Transactional
    public void markProcessing(Long id) {
        find(id).markProcessing();
    }

    @Transactional
    public void markCompleted(Long id, OpenAiResult result) {
        find(id).markCompleted(
                result.text(),result.model(),result.usageDto().inputTokens(),result.usageDto().outputTokens()
        );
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
