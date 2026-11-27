package com.aigateway.ai_gateway.ai;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

@Repository
public interface AiRequestRepository extends JpaRepository<AiRequest, Long> {
    Page<AiRequest> findByStatus(RequestStatus status, Pageable pageable);

    List<AiRequest> findByStatusInAndCreatedAtBefore(Collection<RequestStatus> statuses, Instant before);
}