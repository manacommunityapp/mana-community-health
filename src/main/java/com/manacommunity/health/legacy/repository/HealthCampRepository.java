package com.manacommunity.health.legacy.repository;

import com.manacommunity.health.legacy.entity.HealthCamp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface HealthCampRepository extends JpaRepository<HealthCamp, Long> {
    List<HealthCamp> findByTenantIdAndCampDateGreaterThanEqualOrderByCampDateAsc(Long tenantId, LocalDate date);
}