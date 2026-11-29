package com.aigateway.ai_gateway.conversation;

import com.aigateway.ai_gateway.ai.RequestStatus;
import com.aigateway.ai_gateway.common.ResourceNotFoundException;
import com.aigateway.ai_gateway.conversation.dto.MessageResponseDto;
import com.aigateway.ai_gateway.openai.ChatTurn;
import com.aigateway.ai_gateway.openai.OpenAiResult;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class ConversationRecorder {

    private static final int MAX_HISTORY = 20;

    public record PreparedTurn(Long userMessageId, List<ChatTurn> turns) {
    }

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;

    public ConversationRecorder(ConversationRepository conversationRepository,
                                MessageRepository messageRepository) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
    }

    @Transactional
    public PreparedTurn startTurn(Long conversationId, String content) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation " + conversationId + " not found"));

        // newest MAX_HISTORY completed messages, then flip back to oldest-first
        List<Message> recent = new ArrayList<>(messageRepository.findByConversationIdAndStatus(
                conversationId, RequestStatus.COMPLETED,
                PageRequest.of(0, MAX_HISTORY, Sort.by("id").descending())));
        Collections.reverse(recent);

        List<ChatTurn> turns = new ArrayList<>(recent.stream()
                .map(m -> new ChatTurn(m.getRole().name().toLowerCase(), m.getContent()))
                .toList());
        turns.add(new ChatTurn("user", content));

        Message userMessage = Message.user(content);
        userMessage.setConversation(conversation);
        messageRepository.save(userMessage);

        return new PreparedTurn(userMessage.getId(), turns);
    }

    @Transactional
    public MessageResponseDto completeTurn(Long userMessageId, OpenAiResult result) {
        Message userMessage = find(userMessageId);
        userMessage.markCompleted();

        Message reply = Message.assistant(result.text(), result.model(),
                result.usageDto().inputTokens(), result.usageDto().outputTokens());
        reply.setConversation(userMessage.getConversation());
        return MessageResponseDto.from(messageRepository.save(reply));
    }

    @Transactional
    public void failTurn(Long userMessageId, String errorMessage) {
        find(userMessageId).markFailed(errorMessage);
    }

    private Message find(Long id) {
        return messageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Message " + id + " not found"));
    }
}