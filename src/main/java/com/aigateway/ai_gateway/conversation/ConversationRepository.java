package com.aigateway.ai_gateway.conversation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {
    @Query("select c from Conversation c left join fetch c.messages where c.id = :id")
    Optional<Conversation> findWithMessagesById(@Param("id") Long id);
}
