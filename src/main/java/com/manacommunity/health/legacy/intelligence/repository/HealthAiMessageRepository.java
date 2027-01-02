package com.manacommunity.health.legacy.intelligence.repository;

import com.manacommunity.health.legacy.intelligence.entity.HealthAiMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HealthAiMessageRepository extends JpaRepository<HealthAiMessage, Long> {
    List<HealthAiMessage> findBySessionIdOrderByCreatedAtAsc(Long sessionId);
}
