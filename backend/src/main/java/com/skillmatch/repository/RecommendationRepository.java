package com.skillmatch.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.skillmatch.entity.Recommendation;

public interface RecommendationRepository extends JpaRepository<Recommendation, Long> {
    List<Recommendation> findByAnalysisIdOrderByPriorityAsc(Long analysisId);
}
