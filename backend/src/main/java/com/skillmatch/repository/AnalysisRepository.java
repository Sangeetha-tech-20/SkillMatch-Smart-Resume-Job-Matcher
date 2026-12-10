package com.skillmatch.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.skillmatch.entity.Analysis;

public interface AnalysisRepository extends JpaRepository<Analysis, Long> {
    List<Analysis> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<Analysis> findByIdAndUserId(Long id, Long userId);
    long countByUserId(Long userId);

    @Query("select coalesce(avg(a.matchPercentage), 0) from Analysis a where a.user.id = :userId")
    double averageMatchPercentage(@Param("userId") Long userId);

    @Query("select coalesce(max(a.matchPercentage), 0) from Analysis a where a.user.id = :userId")
    double bestMatchPercentage(@Param("userId") Long userId);
}
