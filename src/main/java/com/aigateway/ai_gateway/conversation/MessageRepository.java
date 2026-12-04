package com.aigateway.ai_gateway.conversation;

import com.aigateway.ai_gateway.ai.RequestStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByConversationIdAndStatus(Long conversationId, RequestStatus status, Pageable pageable);

    List<Message> findByStatus(RequestStatus status);
}