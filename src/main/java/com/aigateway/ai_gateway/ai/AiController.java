package com.aigateway.ai_gateway.ai;

import com.aigateway.ai_gateway.common.PageResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiController {
    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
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
}
