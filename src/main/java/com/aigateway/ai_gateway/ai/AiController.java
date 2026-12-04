package com.aigateway.ai_gateway.ai;

import com.aigateway.ai_gateway.ai.dto.*;
import com.aigateway.ai_gateway.common.PageResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiController {
    private final AiService aiService;
    private final ExtractService extractService;
    private final AskService askService;

    public AiController(AiService aiService, ExtractService extractService, AskService askService) {
        this.aiService = aiService;
        this.extractService = extractService;
        this.askService = askService;
    }

    @GetMapping("/requests")
    public PageResponse<AiRequestResponse> requests(@RequestParam(required = false) RequestStatus status,
                                                    @RequestParam(defaultValue = "0") int page,
                                                    @RequestParam(defaultValue = "10") int size) {
        return aiService.getRequests(status, page, size);
    }

    @GetMapping("/requests/{id}")
    public AiRequestResponse request(@PathVariable() Long id) {
        return aiService.getRequestById(id);
    }

    @PostMapping("/generate")
    public GenerateResponse generate(@Valid @RequestBody GenerateRequest request) {
        return aiService.generate(request.prompt());
    }

    @PostMapping("/search")
    public SearchResponse search(@Valid @RequestBody SearchRequest request) {
        return aiService.search(request.prompt());
    }

    @PostMapping("/extract")
    public PersonInfo extract(@Valid @RequestBody ExtractRequest request) {
        return extractService.extract(request.text());
    }

    @PostMapping("/ask")
    public AskResponse ask(@Valid @RequestBody AskRequest request) {
        return askService.ask(request.prompt());
    }
}
