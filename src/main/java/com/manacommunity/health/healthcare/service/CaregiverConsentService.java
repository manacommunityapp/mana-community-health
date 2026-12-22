package com.manacommunity.health.healthcare.service;

import com.manacommunity.common.exception.ResourceNotFoundException;
import com.manacommunity.common.exception.UnauthorizedActionException;
import com.manacommunity.health.healthcare.entity.CaregiverConsent;
import com.manacommunity.health.healthcare.repository.CaregiverConsentRepository;
import com.manacommunity.health.privacy.HealthDataAccess;
import com.manacommunity.health.privacy.HealthDataIsolationGuard;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CaregiverConsentService {

    private final CaregiverConsentRepository repo;

    @Transactional
    public CaregiverConsent grantConsent(CaregiverConsent consent) {
        return repo.save(consent);
    }

    @Transactional
    public CaregiverConsent revokeConsent(Long id, Long revokedBy, Long communityId, boolean isAdmin, boolean isSuperAdmin) {
        CaregiverConsent c = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Caregiver consent not found with id: " + id));
        if (!isSuperAdmin && (communityId == null || !communityId.equals(c.getCommunityId()))) {
            throw new UnauthorizedActionException("Access denied: consent belongs to another community");
        }
        boolean isOwner = c.getPatientUserId() != null && c.getPatientUserId().equals(revokedBy);
        if (!isOwner && !isAdmin && !isSuperAdmin) {
            throw new UnauthorizedActionException("Access denied: cannot revoke another patient's consent");
        }
        c.setRevoked(true);
        c.setRevokedAt(Instant.now());
        c.setRevokedBy(revokedBy);
        c.setUpdatedAt(Instant.now());
        return repo.save(c);
    }

    @HealthDataAccess(recordType = "CAREGIVER_CONSENT", purpose = "PATIENT_VIEW")
    public List<CaregiverConsent> getActiveConsentsForPatient(Long communityId, Long patientUserId) {
        HealthDataIsolationGuard.assertNotCommunityFeedContext();
        return repo.findByCommunityIdAndPatientUserIdAndRevokedFalse(communityId, patientUserId);
    }

    @HealthDataAccess(recordType = "CAREGIVER_CONSENT", purpose = "CAREGIVER_VIEW")
    public List<CaregiverConsent> getActiveConsentsForCaregiver(Long communityId, Long caregiverUserId) {
        HealthDataIsolationGuard.assertNotCommunityFeedContext();
        return repo.findByCommunityIdAndCaregiverUserIdAndRevokedFalse(communityId, caregiverUserId);
    }
}
