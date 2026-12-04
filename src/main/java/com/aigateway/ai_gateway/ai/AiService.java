package com.aigateway.ai_gateway.ai;

import com.aigateway.ai_gateway.ai.dto.AiRequestResponse;
import com.aigateway.ai_gateway.ai.dto.GenerateResponse;
import com.aigateway.ai_gateway.ai.dto.SearchResponse;
import com.aigateway.ai_gateway.common.OpenAiException;
import com.aigateway.ai_gateway.common.PageResponse;
import com.aigateway.ai_gateway.common.ResourceNotFoundException;
import com.aigateway.ai_gateway.openai.OpenAiClient;
import com.aigateway.ai_gateway.openai.OpenAiResult;
import com.aigateway.ai_gateway.openai.dto.OpenAiSearchResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AiService {
    private final OpenAiClient openAiClient;
    private final AiRequestRecorder recorder;
    private final AiRequestRepository aiRequestRepository;


    public AiService(OpenAiClient openAiClient, AiRequestRecorder aiRequestRecorder, AiRequestRepository aiRequestRepository) {
        this.openAiClient = openAiClient;
        this.recorder = aiRequestRecorder;
        this.aiRequestRepository = aiRequestRepository;
    }

    @Transactional(readOnly = true)
    public AiRequestResponse getRequestById(Long id) {
        return aiRequestRepository.findById(id)
                .map(AiRequestResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("AI request " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public PageResponse<AiRequestResponse> getRequests(RequestStatus status, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.clamp(size, 1, 50);
        PageRequest pageRequest = PageRequest.of(safePage, safeSize, Sort.by("createdAt").descending());

        Page<AiRequest> result = status == null
                ? aiRequestRepository.findAll(pageRequest)
                : aiRequestRepository.findByStatus(status, pageRequest);

        return PageResponse.from(result.map(AiRequestResponse::from));
    }

    public GenerateResponse generate(String prompt) {
        Long id = recorder.createPending(prompt);
        recorder.markProcessing(id);
        try {
            OpenAiResult result = openAiClient.generate(prompt);
            recorder.markCompleted(id, result);
            return new GenerateResponse(RequestStatus.COMPLETED, result.text(), result.model(), result.usageDto());
        } catch (RuntimeException e) {
            recorder.markFailed(id, e.getMessage());
            throw e;
        }
    }

    public SearchResponse search(String prompt) {
        Long id = recorder.createPending(prompt);
        recorder.markProcessing(id);
        try {
            OpenAiSearchResult search = openAiClient.generateWithSearch(prompt);
            recorder.markCompleted(id, search);

            OpenAiResult r = search.result();
            List<SearchResponse.SourceDto> sources = search.sources().stream()
                    .map(s -> new SearchResponse.SourceDto(s.title(), s.url()))
                    .toList();

            return new SearchResponse(id, RequestStatus.COMPLETED, r.text(),
                    !search.toolCalls().isEmpty(), sources, r.model(), r.usageDto()
            );
        } catch (RuntimeException e) {
            String message = e instanceof OpenAiException ? e.getMessage() : "Unexpected error";
            recorder.markFailed(id, message);
            throw e;
        }
    }


}
