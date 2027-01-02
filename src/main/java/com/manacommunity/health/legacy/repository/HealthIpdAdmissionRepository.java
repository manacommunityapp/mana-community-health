package com.manacommunity.health.legacy.repository;

import com.manacommunity.health.legacy.entity.HealthIpdAdmission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HealthIpdAdmissionRepository extends JpaRepository<HealthIpdAdmission, Long> {
    List<HealthIpdAdmission> findByTenantIdAndResidentUserIdOrderByCreatedAtDesc(Long tenantId, Long residentUserId);
    Optional<HealthIpdAdmission> findByAdmissionUuid(UUID admissionUuid);
}
