package com.manacommunity.health.legacy.repository;

import com.manacommunity.health.legacy.entity.HealthQualification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HealthQualificationRepository extends JpaRepository<HealthQualification, Long> {
    List<HealthQualification> findByDoctorId(Long doctorId);
}