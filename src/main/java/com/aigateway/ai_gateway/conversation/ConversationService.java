package com.aigateway.ai_gateway.conversation;

import com.aigateway.ai_gateway.common.OpenAiException;
import com.aigateway.ai_gateway.common.ResourceNotFoundException;
import com.aigateway.ai_gateway.conversation.dto.ConversationResponseDto;
import com.aigateway.ai_gateway.conversation.dto.CreateConversationRequestDto;
import com.aigateway.ai_gateway.conversation.dto.MessageResponseDto;
import com.aigateway.ai_gateway.conversation.dto.SendMessageRequestDto;
import com.aigateway.ai_gateway.openai.OpenAiClient;
import com.aigateway.ai_gateway.openai.OpenAiResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final ConversationRecorder recorder;
    private final OpenAiClient openAiClient;


    public ConversationService(ConversationRepository conversationRepository, ConversationRecorder recorder, OpenAiClient openAiClient) {
        this.conversationRepository = conversationRepository;
        this.recorder = recorder;
        this.openAiClient = openAiClient;
    }

    public ConversationResponseDto createConversation(CreateConversationRequestDto requestDto) {
        String title = (requestDto.title() == null || requestDto.title().isBlank())
                ? "New conversation" : requestDto.title().trim();
        Conversation saved = conversationRepository.save(new Conversation(title));
        return ConversationResponseDto.from(saved);
    }

    public MessageResponseDto sendMessage(Long conversationId, SendMessageRequestDto request) {
        ConversationRecorder.PreparedTurn turn =
                recorder.startTurn(conversationId, request.content(), request.fileIds());
        try {
            OpenAiResult result = openAiClient.generate(turn.turns());
            return recorder.completeTurn(turn.userMessageId(), result);
        } catch (RuntimeException e) {
            String message = e instanceof OpenAiException ? e.getMessage() : "Unexpected error";
            recorder.failTurn(turn.userMessageId(), message);
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public ConversationResponseDto getConversation(Long id) {
        return conversationRepository.findWithMessagesById(id).map(ConversationResponseDto::from)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation " + id + " not found"));
    }


}
