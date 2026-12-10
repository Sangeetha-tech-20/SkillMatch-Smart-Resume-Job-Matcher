package com.skillmatch.dto.dashboard;

import java.util.List;

public record DashboardResponse(
        long totalResumes,
        long totalAnalyses,
        double averageMatchPercentage,
        double bestMatchPercentage,
        List<RecentAnalysisResponse> recentAnalyses
) {
}
