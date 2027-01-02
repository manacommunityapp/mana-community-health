package com.manacommunity.health.legacy.repository;

import com.manacommunity.health.legacy.entity.HealthCareJourney;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HealthCareJourneyRepository extends JpaRepository<HealthCareJourney, Long> {
    List<HealthCareJourney> findByTenantIdAndResidentUserIdOrderByCreatedAtDesc(Long tenantId, Long residentUserId);
    Optional<HealthCareJourney> findByCareJourneyUuid(UUID careJourneyUuid);
}
