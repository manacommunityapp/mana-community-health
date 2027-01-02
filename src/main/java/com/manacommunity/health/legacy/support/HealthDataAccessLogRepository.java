package com.manacommunity.health.legacy.support;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HealthDataAccessLogRepository extends JpaRepository<HealthDataAccessLogger.HealthDataAccessLog, Long> {
    List<HealthDataAccessLogger.HealthDataAccessLog> findBySubjectUserIdOrderByAccessedAtDesc(Long subjectUserId);
    List<HealthDataAccessLogger.HealthDataAccessLog> findTop100BySubjectUserIdOrderByAccessedAtDesc(Long subjectUserId);
}
