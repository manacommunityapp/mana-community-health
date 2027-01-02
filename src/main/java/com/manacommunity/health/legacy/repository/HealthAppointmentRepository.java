package com.manacommunity.health.legacy.repository;

import com.manacommunity.health.legacy.entity.HealthAppointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository("legacyHealthAppointmentRepository")
public interface HealthAppointmentRepository extends JpaRepository<HealthAppointment, Long> {
    List<HealthAppointment> findByTenantIdAndDoctorIdAndSlotDate(Long tenantId, Long doctorId, LocalDate slotDate);
    List<HealthAppointment> findByTenantIdAndBookedByUserIdOrderBySlotDateDescSlotStartTimeDesc(Long tenantId, Long userId);
    Optional<HealthAppointment> findByAppointmentUuid(UUID uuid);
    List<HealthAppointment> findByDoctorIdAndSlotDateBetween(Long doctorId, LocalDate from, LocalDate to);
    List<HealthAppointment> findByTenantIdAndDoctorIdAndSlotDateGreaterThanEqualOrderBySlotDateAscSlotStartTimeAsc(
            Long tenantId, Long doctorId, LocalDate from);

    List<HealthAppointment> findByPaymentOrderId(Long paymentOrderId);
}
