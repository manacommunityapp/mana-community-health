package com.manacommunity.health.healthcare.repository;

import com.manacommunity.health.healthcare.entity.CaregiverConsent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CaregiverConsentRepository extends JpaRepository<CaregiverConsent, Long> {
    List<CaregiverConsent> findByCommunityIdAndPatientUserIdAndRevokedFalse(Long communityId, Long patientUserId);
    List<CaregiverConsent> findByCommunityIdAndCaregiverUserIdAndRevokedFalse(Long communityId, Long caregiverUserId);
}
