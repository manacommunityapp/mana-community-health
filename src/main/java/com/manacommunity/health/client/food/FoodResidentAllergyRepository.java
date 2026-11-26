package com.manacommunity.health.client.food;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FoodResidentAllergyRepository extends JpaRepository<FoodResidentAllergy, Long> {

    List<FoodResidentAllergy> findByProfileId(Long profileId);
}
