package com.manacommunity.health.wellness.repository;

import com.manacommunity.health.wellness.entity.ExerciseCatalog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExerciseCatalogRepository extends JpaRepository<ExerciseCatalog, Long> {
    List<ExerciseCatalog> findByNameContainingIgnoreCaseOrNameLocalContainingIgnoreCase(String name, String nameLocal);
    List<ExerciseCatalog> findByCategoryIgnoreCase(String category);
}
