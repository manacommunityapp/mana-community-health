package com.manacommunity.health.healthcare.service;

import com.manacommunity.common.exception.ResourceNotFoundException;
import com.manacommunity.common.exception.UnauthorizedActionException;
import com.manacommunity.health.healthcare.entity.Referral;
import com.manacommunity.health.healthcare.repository.ReferralRepository;
import com.manacommunity.health.privacy.HealthDataAccess;
import com.manacommunity.health.privacy.HealthDataIsolationGuard;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReferralService {

    private final ReferralRepository repo;

    @Transactional
    public Referral create(Referral referral) {
        return repo.save(referral);
    }

    @Transactional
    public Referral markAppointmentBooked(Long id, LocalDate appointmentDate, Long communityId, boolean isSuperAdmin) {
        Referral r = findAuthorizedReferral(id, communityId, isSuperAdmin);
        r.setAppointmentBooked(true);
        r.setAppointmentDate(appointmentDate);
        r.setStatus("APPOINTMENT_BOOKED");
        r.setUpdatedAt(Instant.now());
        return repo.save(r);
    }

    @Transactional
    public Referral updateOutcome(Long id, String outcomeNotes, String feedbackToReferrer, String status,
                                  Long communityId, boolean isSuperAdmin) {
        Referral r = findAuthorizedReferral(id, communityId, isSuperAdmin);
        r.setOutcomeNotes(outcomeNotes);
        r.setFeedbackToReferrer(feedbackToReferrer);
        r.setStatus(status);
        r.setUpdatedAt(Instant.now());
        return repo.save(r);
    }

    private Referral findAuthorizedReferral(Long id, Long communityId, boolean isSuperAdmin) {
        Referral r = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Referral not found with id: " + id));
        if (!isSuperAdmin && (communityId == null || !communityId.equals(r.getCommunityId()))) {
            throw new UnauthorizedActionException("Access denied: referral belongs to another community");
        }
        return r;
    }

    @HealthDataAccess(recordType = "REFERRAL", purpose = "COMMUNITY_VIEW")
    public List<Referral> getByCommunity(Long communityId) {
        HealthDataIsolationGuard.assertNotCommunityFeedContext();
        return repo.findByCommunityIdOrderByCreatedAtDesc(communityId);
    }

    @HealthDataAccess(recordType = "REFERRAL", purpose = "PATIENT_VIEW")
    public List<Referral> getByPatient(Long communityId, Long patientUserId) {
        HealthDataIsolationGuard.assertNotCommunityFeedContext();
        return repo.findByCommunityIdAndPatientUserId(communityId, patientUserId);
    }

    @HealthDataAccess(recordType = "REFERRAL", purpose = "PENDING_VIEW")
    public List<Referral> getPendingReferrals(Long communityId) {
        HealthDataIsolationGuard.assertNotCommunityFeedContext();
        return repo.findByCommunityIdAndStatus(communityId, "PENDING");
    }
}
