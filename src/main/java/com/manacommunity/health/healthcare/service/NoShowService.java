package com.manacommunity.health.healthcare.service;

import com.manacommunity.common.exception.ResourceNotFoundException;
import com.manacommunity.common.exception.UnauthorizedActionException;
import com.manacommunity.health.healthcare.entity.AppointmentNoShow;
import com.manacommunity.health.healthcare.repository.AppointmentNoShowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NoShowService {

    private final AppointmentNoShowRepository repo;

    @Transactional
    public AppointmentNoShow recordNoShow(Long communityId, Long appointmentId, Long doctorId,
                                          Long patientUserId, BigDecimal feeCharged) {
        AppointmentNoShow ns = new AppointmentNoShow();
        ns.setCommunityId(communityId);
        ns.setAppointmentId(appointmentId);
        ns.setDoctorId(doctorId);
        ns.setPatientUserId(patientUserId);
        ns.setNoShowAt(Instant.now());
        ns.setFeeCharged(feeCharged);
        return repo.save(ns);
    }

    @Transactional
    public AppointmentNoShow waiveFee(Long id, Long reviewedBy, String reason, Long communityId, boolean isSuperAdmin) {
        AppointmentNoShow ns = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No-show record not found with id: " + id));
        if (!isSuperAdmin && (communityId == null || !communityId.equals(ns.getCommunityId()))) {
            throw new UnauthorizedActionException("Access denied: no-show record belongs to another community");
        }
        ns.setFeeWaived(true);
        ns.setWaiverReason(reason);
        ns.setReviewedBy(reviewedBy);
        return repo.save(ns);
    }

    public List<AppointmentNoShow> getByCommunity(Long communityId) {
        return repo.findByCommunityIdOrderByNoShowAtDesc(communityId);
    }

    public int countByPatient(Long communityId, Long patientUserId) {
        return repo.countByCommunityIdAndPatientUserId(communityId, patientUserId);
    }
}
