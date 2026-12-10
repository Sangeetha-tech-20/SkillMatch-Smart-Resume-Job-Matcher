package com.skillmatch.dto.analysis;

import java.time.LocalDateTime;
import java.util.List;

import com.skillmatch.dto.job.JobDescriptionResponse;
import com.skillmatch.dto.resume.ResumeResponse;

public record AnalysisResponse(
        Long id,
        double matchPercentage,
        int requiredSkillCount,
        int matchedSkillCount,
        String overallResult,
        List<String> matchedSkills,
        List<String> missingSkills,
        List<String> additionalSkills,
        List<String> recommendations,
        ResumeResponse resume,
        JobDescriptionResponse job,
        LocalDateTime createdAt
) {
}
