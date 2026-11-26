package com.manacommunity.health.wellness.repository;

import com.manacommunity.health.wellness.entity.WellnessProvider;
import com.manacommunity.health.wellness.enums.WellnessEnums.WellnessProviderType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WellnessProviderRepository extends JpaRepository<WellnessProvider, Long> {
    List<WellnessProvider> findByProviderTypeAndActiveTrue(WellnessProviderType providerType);
    List<WellnessProvider> findByActiveTrue();
    List<WellnessProvider> findByCommunityIdAndActiveTrue(Long communityId);
}
