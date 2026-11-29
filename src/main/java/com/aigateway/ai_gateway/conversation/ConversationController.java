package com.aigateway.ai_gateway.conversation;

import com.aigateway.ai_gateway.conversation.dto.ConversationResponseDto;
import com.aigateway.ai_gateway.conversation.dto.CreateConversationRequestDto;
import com.aigateway.ai_gateway.conversation.dto.MessageResponseDto;
import com.aigateway.ai_gateway.conversation.dto.SendMessageRequestDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class ConversationController {

    private final ConversationService conversationService;

    public ConversationController(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    @PostMapping("/conversations")
    @ResponseStatus(HttpStatus.CREATED)
    public ConversationResponseDto createConversation(@Valid @RequestBody CreateConversationRequestDto requestDto) {
        return conversationService.createConversation(requestDto);
    }

    @PostMapping("/conversations/{id}/messages")
    public MessageResponseDto sendMessage(@PathVariable Long id, @Valid @RequestBody SendMessageRequestDto requestDto) {
        return conversationService.sendMessage(id, requestDto);
    }

    @GetMapping("/conversations/{id}")
    public ConversationResponseDto conversations(@PathVariable Long id) {
        return conversationService.getConversation(id);
    }

}
