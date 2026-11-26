package com.manacommunity.health.wellness.repository;

import com.manacommunity.health.wellness.entity.FitnessStreak;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FitnessStreakRepository extends JpaRepository<FitnessStreak, Long> {
    Optional<FitnessStreak> findByUserId(Long userId);
}
