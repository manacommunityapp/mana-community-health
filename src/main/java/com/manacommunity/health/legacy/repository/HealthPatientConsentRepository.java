package com.manacommunity.health.legacy.repository;

import com.manacommunity.health.legacy.entity.HealthPatientConsent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface HealthPatientConsentRepository extends JpaRepository<HealthPatientConsent, Long> {
    Optional<HealthPatientConsent> findByPatientIdAndProviderIdAndIsActiveTrue(UUID patientId, Long providerId);
}