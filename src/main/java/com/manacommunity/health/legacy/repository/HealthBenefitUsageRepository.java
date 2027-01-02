package com.manacommunity.health.legacy.repository;

import com.manacommunity.health.legacy.entity.HealthBenefitUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HealthBenefitUsageRepository extends JpaRepository<HealthBenefitUsage, Long> {
    Optional<HealthBenefitUsage> findByTenantIdAndResidentUserId(Long tenantId, Long residentUserId);
}