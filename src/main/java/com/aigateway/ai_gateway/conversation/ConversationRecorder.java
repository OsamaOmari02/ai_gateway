package com.aigateway.ai_gateway.conversation;

import com.aigateway.ai_gateway.ai.RequestStatus;
import com.aigateway.ai_gateway.common.InvalidFileException;
import com.aigateway.ai_gateway.common.ResourceNotFoundException;
import com.aigateway.ai_gateway.conversation.dto.MessageResponseDto;
import com.aigateway.ai_gateway.file.StoredFile;
import com.aigateway.ai_gateway.file.StoredFileRepository;
import com.aigateway.ai_gateway.file.StoredFileStatus;
import com.aigateway.ai_gateway.openai.ChatTurn;
import com.aigateway.ai_gateway.openai.OpenAiResult;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class ConversationRecorder {

    private static final int MAX_HISTORY = 20;

    public record PreparedTurn(Long userMessageId, List<ChatTurn> turns) {
    }

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final StoredFileRepository storedFileRepository;


    public ConversationRecorder(ConversationRepository conversationRepository,
                                MessageRepository messageRepository, StoredFileRepository storedFileRepository) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.storedFileRepository = storedFileRepository;
    }

    @Transactional
    public PreparedTurn startTurn(Long conversationId, String content, List<Long> fileIds) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation " + conversationId + " not found"));
        // 1. validate and attach files
        List<String> openAiFileIds = new ArrayList<>();
        if (fileIds != null && !fileIds.isEmpty()) {
            Set<Long> wanted = new LinkedHashSet<>(fileIds);
            List<StoredFile> files = storedFileRepository.findAllById(wanted);
            if (files.size() != wanted.size()) {
                throw new InvalidFileException("One or more files do not exist");
            }
            for (StoredFile file : files) {
                if (file.getStatus() != StoredFileStatus.READY) {
                    throw new InvalidFileException("File " + file.getId() + " is not ready");
                }
                conversation.getFiles().add(file);          // owning side, so the join row is written at commit
                openAiFileIds.add(file.getOpenaiFileId());
            }
        }

        // 2. history: newest MAX_HISTORY completed messages, oldest first
        List<Message> recent = new ArrayList<>(messageRepository.findByConversationIdAndStatus(
                conversationId, RequestStatus.COMPLETED,
                PageRequest.of(0, MAX_HISTORY, Sort.by("id").descending())));
        Collections.reverse(recent);

        List<ChatTurn> turns = new ArrayList<>(recent.stream()
                .map(m -> new ChatTurn(m.getRole().name().toLowerCase(), m.getContent()))
                .toList());
        turns.add(new ChatTurn("user", content, openAiFileIds));

        // 3. save the user message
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

    @Transactional
    public int failInterrupted() {
        List<Message> stuck = messageRepository.findByStatus(RequestStatus.PROCESSING);
        stuck.forEach(m -> m.markFailed("Interrupted by server restart"));
        return stuck.size();
    }

    private Message find(Long id) {
        return messageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Message " + id + " not found"));
    }

}