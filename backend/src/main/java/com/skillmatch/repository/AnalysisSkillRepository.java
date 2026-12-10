package com.skillmatch.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.skillmatch.entity.AnalysisSkill;

public interface AnalysisSkillRepository extends JpaRepository<AnalysisSkill, Long> {
    List<AnalysisSkill> findByAnalysisIdOrderBySkillNameAsc(Long analysisId);
}
