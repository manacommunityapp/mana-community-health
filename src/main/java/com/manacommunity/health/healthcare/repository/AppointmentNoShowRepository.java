package com.manacommunity.health.healthcare.repository;

import com.manacommunity.health.healthcare.entity.AppointmentNoShow;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AppointmentNoShowRepository extends JpaRepository<AppointmentNoShow, Long> {
    List<AppointmentNoShow> findByCommunityIdOrderByNoShowAtDesc(Long communityId);
    List<AppointmentNoShow> findByCommunityIdAndDoctorId(Long communityId, Long doctorId);
    List<AppointmentNoShow> findByCommunityIdAndPatientUserId(Long communityId, Long patientUserId);
    int countByCommunityIdAndPatientUserId(Long communityId, Long patientUserId);
}
