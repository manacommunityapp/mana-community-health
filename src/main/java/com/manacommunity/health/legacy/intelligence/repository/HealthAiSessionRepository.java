package com.manacommunity.health.legacy.intelligence.repository;

import com.manacommunity.health.legacy.intelligence.entity.HealthAiSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface HealthAiSessionRepository extends JpaRepository<HealthAiSession, Long> {
    List<HealthAiSession> findByTenantIdAndResidentUserIdOrderByUpdatedAtDesc(Long tenantId, Long residentUserId);
    Optional<HealthAiSession> findBySessionUuid(UUID sessionUuid);
}
