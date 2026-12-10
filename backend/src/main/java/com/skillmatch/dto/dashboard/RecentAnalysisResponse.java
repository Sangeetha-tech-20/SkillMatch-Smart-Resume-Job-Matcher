package com.skillmatch.dto.dashboard;

import java.time.LocalDateTime;

import com.skillmatch.entity.Analysis;

public record RecentAnalysisResponse(
        Long id,
        String jobTitle,
        String companyName,
        double matchPercentage,
        String overallResult,
        LocalDateTime createdAt
) {
    public static RecentAnalysisResponse from(Analysis analysis) {
        return new RecentAnalysisResponse(
                analysis.getId(),
                analysis.getJobDescription().getJobTitle(),
                analysis.getJobDescription().getCompanyName(),
                analysis.getMatchPercentage(),
                analysis.getOverallResult(),
                analysis.getCreatedAt()
        );
    }
}
